package org.example.ex_02.splitter;

import org.springframework.ai.transformer.splitter.TextSplitter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
public class MarkdownHeaderSplitter extends TextSplitter {

    private static final Pattern HEADER_PATTERN = Pattern.compile("(?m)^(#{1,6}\\s+.*)$");
    private final int minChunkSizeChars;

    public MarkdownHeaderSplitter() {
        this(50);
    }

    public MarkdownHeaderSplitter(int minChunkSizeChars) {
        this.minChunkSizeChars = minChunkSizeChars;
    }

    @Override
    protected List<String> splitText(String text) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return chunks;
        }

        Matcher matcher = HEADER_PATTERN.matcher(text);
        List<Integer> headerPositions = new ArrayList<>();
        List<String> headers = new ArrayList<>();

        while (matcher.find()) {
            headerPositions.add(matcher.start());
            headers.add(matcher.group(1));
        }

        if (headerPositions.isEmpty()) {
            // Không có markdown header, trả về toàn bộ text nếu đủ độ dài
            if (text.trim().length() >= minChunkSizeChars) {
                chunks.add(text.trim());
            }
            return chunks;
        }

        // Xử lý đoạn mở đầu trước header đầu tiên (nếu có)
        if (headerPositions.get(0) > 0) {
            String preamble = text.substring(0, headerPositions.get(0)).trim();
            if (preamble.length() >= minChunkSizeChars) {
                chunks.add(preamble);
            }
        }

        // Tách từng section theo header
        for (int i = 0; i < headerPositions.size(); i++) {
            int start = headerPositions.get(i);
            int end = (i + 1 < headerPositions.size()) ? headerPositions.get(i + 1) : text.length();
            String sectionContent = text.substring(start, end).trim();

            if (sectionContent.length() >= minChunkSizeChars) {
                chunks.add(sectionContent);
            } else if (!chunks.isEmpty() && sectionContent.length() > 0) {
                // Bảo vệ ngữ cảnh: nếu chunk quá nhỏ, merge vào chunk trước đó tránh mẩu vụn
                int lastIdx = chunks.size() - 1;
                chunks.set(lastIdx, chunks.get(lastIdx) + "\n\n" + sectionContent);
            } else if (sectionContent.length() > 0) {
                chunks.add(sectionContent);
            }
        }

        return chunks;
    }

    public int getMinChunkSizeChars() {
        return minChunkSizeChars;
    }
}
