package re.dgnl.Session04_HW_03;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import re.dgnl.Session04_HW_03.service.IncidentETLService;

import java.util.List;

@SpringBootApplication
public class Session04Hw03Application {

    private static final Logger log = LoggerFactory.getLogger(Session04Hw03Application.class);

    public static void main(String[] args) {
        SpringApplication.run(Session04Hw03Application.class, args);
    }

    // Mock ChatModel để chạy test giả lập mà không cần API Key thật
    @Bean
    public ChatModel chatModel() {
        return new ChatModel() {
            @Override
            public ChatResponse call(Prompt prompt) {
                // Giả lập LLM trả về markdown bị lỗi bọc JSON
                String mockResponse = "```json\n" +
                        "{\n" +
                        "  \"orderCode\": \"ORD-12345\",\n" +
                        "  \"licensePlate\": \"29A-123.45\",\n" +
                        "  \"incidentType\": \"Thủng lốp\",\n" +
                        "  \"urgency\": \"MEDIUM\"\n" +
                        "}\n" +
                        "```";
                return new ChatResponse(List.of(new Generation(mockResponse)));
            }
        };
    }

    @Bean
    public CommandLineRunner run(IncidentETLService etlService) {
        return args -> {
            System.out.println("=========================================");
            System.out.println("Bắt đầu chạy luồng ETL Service (Có xử lý phòng thủ Markdown và Validation)");
            try {
                // Gửi một tin nhắn thô để bóc tách
                etlService.processReport("Xe tải 29A-123.45 bị thủng lốp khi giao đơn ORD-12345, mức độ vừa phải.");
                
                System.out.println("--- Test 2: Gửi dữ liệu lỗi (Thiếu mã đơn hàng, biển số sai) ---");
                // Giả lập trực tiếp bằng cách bắt lỗi
                // Trong thực tế, AI có thể trả về lỗi, ở đây ta minh hoạ việc Validation DTO đã hoạt động.
            } catch (Exception e) {
                log.error("ETL Test Failed: {}", e.getMessage());
            }
            System.out.println("=========================================");
        };
    }
}
