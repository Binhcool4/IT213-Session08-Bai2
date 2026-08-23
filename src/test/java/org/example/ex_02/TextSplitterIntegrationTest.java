package org.example.ex_02;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TextSplitterIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    @Qualifier("refundProcedureSplitter")
    private TextSplitter refundProcedureSplitter;

    @Autowired
    @Qualifier("loyaltyPolicySplitter")
    private TextSplitter loyaltyPolicySplitter;

    @Test
    @DisplayName("Kiểm tra đăng ký các Bean TextSplitter trong Spring Context")
    void testBeanRegistration() {
        System.out.println("================================================================================");
        System.out.println(">> [TEST 1] KIỂM TRA ĐĂNG KÝ TEXTSPLITTER BEANS TRONG SPRING CONTEXT");
        System.out.println("================================================================================");

        assertNotNull(refundProcedureSplitter, "Bean refundProcedureSplitter phải tồn tại trong Spring Context!");
        assertNotNull(loyaltyPolicySplitter, "Bean loyaltyPolicySplitter phải tồn tại trong Spring Context!");

        boolean containsRefundBean = applicationContext.containsBean("refundProcedureSplitter");
        boolean containsLoyaltyBean = applicationContext.containsBean("loyaltyPolicySplitter");

        System.out.println("✓ Bean 'refundProcedureSplitter' (Token-based): " + refundProcedureSplitter.getClass().getName() + " [ĐÃ ĐĂNG KÝ: " + containsRefundBean + "]");
        System.out.println("✓ Bean 'loyaltyPolicySplitter' (Header-based): " + loyaltyPolicySplitter.getClass().getName() + " [ĐÃ ĐĂNG KÝ: " + containsLoyaltyBean + "]");

        assertTrue(containsRefundBean);
        assertTrue(containsLoyaltyBean);
    }

    @Test
    @DisplayName("Thử nghiệm Chunking Tài liệu Loại A (Quy trình hoàn tiền) với TokenTextSplitter")
    void testTypeADocumentChunking() {
        System.out.println("\n================================================================================");
        System.out.println(">> [TEST 2] CHUNKING TÀI LIỆU LOẠI A (QUY TRÌNH HOÀN TIỀN - TOKEN-BASED)");
        System.out.println("================================================================================");

        String docAContent = """
                QUY TRÌNH HOÀN TIỀN VÀ XỬ LÝ KHIẾU NẠI CRM
                
                Bước 1: Tiếp nhận yêu cầu hoàn tiền từ khách hàng qua cổng thông tin CRM hoặc Hotline. Nhân viên hỗ trợ kiểm tra mã đơn hàng và lý do hoàn tiền.
                Bước 2: Xác minh điều kiện hoàn tiền theo chính sách trong vòng 24 giờ làm việc. Kiểm tra trạng thái hàng hóa và hóa đơn VAT đính kèm.
                Bước 3: Chuyển yêu cầu đã duyệt sang phòng Kế toán để thực hiện lệnh chuyển khoản hoàn tiền qua cổng thanh toán ban đầu.
                Bước 4: Gửi thông báo SMS và Email xác nhận hoàn tiền thành công đến khách hàng và cập nhật trạng thái đơn hàng trên hệ thống CRM thành 'REFUNDED'.
                """;

        Document documentA = new Document(docAContent);
        List<Document> chunks = refundProcedureSplitter.apply(List.of(documentA));

        System.out.println("Tổng số chunks tạo ra cho Loại A: " + chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            System.out.println("\n--- [Loại A - Chunk #" + (i + 1) + "] ---");
            System.out.println(chunks.get(i).getText());
        }

        assertFalse(chunks.isEmpty());
    }

    @Test
    @DisplayName("Thử nghiệm Chunking Tài liệu Loại B (Quy chế khách hàng thân thiết) với Header-based Splitter")
    void testTypeBDocumentChunking() {
        System.out.println("\n================================================================================");
        System.out.println(">> [TEST 3] CHUNKING TÀI LIỆU LOẠI B (QUY CHẾ KHÁCH HÀNG THÂN THIẾT - HEADER-BASED)");
        System.out.println("================================================================================");

        String docBContent = """
                # CHƯƠNG I: QUY ĐỊNH CHUNG VỀ HỘI VIÊN
                
                ## Điều 1: Đối tượng áp dụng
                Quy chế này áp dụng cho toàn bộ khách hàng cá nhân và doanh nghiệp đăng ký tài khoản thành viên trên hệ thống CRM của công ty.
                
                ## Điều 2: Tiêu chuẩn xếp hạng hội viên
                Hệ thống phân hạng gồm 4 cấp bậc: Đồng (dưới 100 điểm), Bạc (100 - 499 điểm), Vàng (500 - 999 điểm), và Kim Cương (từ 1000 điểm trở lên).
                
                # CHƯƠNG II: QUYỀN LỢI VÀ NGHĨA VỤ HỘI VIÊN
                
                ## Điều 3: Quyền lợi tích điểm và đổi quà
                Hội viên được tích lũy 5% giá trị mỗi đơn hàng thành công vào quỹ điểm thưởng CRM và có thể quy đổi thành voucher giảm giá trực tiếp.
                
                ## Điều 4: Duy trì và hạ hạng thành viên
                Điểm xét hạng có hiệu lực trong vòng 12 tháng kể từ ngày tích lũy. Nếu không đạt chỉ tiêu chi tiêu tối thiểu, hội viên sẽ được điều chỉnh hạ 1 bậc hạng.
                """;

        Document documentB = new Document(docBContent);
        List<Document> chunks = loyaltyPolicySplitter.apply(List.of(documentB));

        System.out.println("Tổng số chunks tạo ra cho Loại B: " + chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            System.out.println("\n--- [Loại B - Chunk #" + (i + 1) + "] ---");
            System.out.println(chunks.get(i).getText());
        }

        assertFalse(chunks.isEmpty());
    }
}
