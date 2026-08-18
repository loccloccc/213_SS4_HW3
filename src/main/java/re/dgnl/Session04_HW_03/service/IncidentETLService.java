package re.dgnl.Session04_HW_03.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import re.dgnl.Session04_HW_03.model.IncidentExtraction;
import re.dgnl.Session04_HW_03.model.IncidentReport;
import re.dgnl.Session04_HW_03.model.Urgency;
import re.dgnl.Session04_HW_03.repository.IncidentRepository;

@Service
public class IncidentETLService {

    private static final Logger log = LoggerFactory.getLogger(IncidentETLService.class);
    
    private final ChatModel chatModel;
    private final IncidentRepository repository;

    public IncidentETLService(ChatModel chatModel, IncidentRepository repository) {
        this.chatModel = chatModel;
        this.repository = repository;
    }

    @Transactional(rollbackFor = Exception.class)
    public IncidentReport processReport(String rawMessage) {
        log.info("Bắt đầu xử lý tin nhắn sự cố thô: {}", rawMessage);
        
        try {
            BeanOutputConverter<IncidentExtraction> converter = new BeanOutputConverter<>(IncidentExtraction.class);
            String formatInstructions = converter.getFormatInstructions();
            Prompt prompt = new Prompt("Phân tích tin nhắn sự cố sau: " + rawMessage + "\n" + formatInstructions);
            
            // Gọi AI
            String response = chatModel.call(prompt).getResult().getOutput().getContent();
            log.debug("Phản hồi thô từ AI: {}", response);
            
            // 1. Làm sạch chuỗi JSON phòng thủ (Loại bỏ Markdown block)
            String cleanedJson = cleanMarkdown(response);
            
            // 2. Map sang DTO (Bao gồm quá trình Validation trong Constructor của DTO)
            IncidentExtraction dto = converter.convert(cleanedJson);
            log.info("Bóc tách thành công ra DTO: {}", dto);
            
            // 3. Map từ DTO sang Entity
            IncidentReport entity = new IncidentReport(
                    dto.orderCode(),
                    dto.licensePlate(),
                    dto.incidentType(),
                    dto.urgency() != null ? Urgency.valueOf(dto.urgency().toUpperCase()) : Urgency.LOW
            );
            
            // 4. Lưu xuống DB trong Transaction
            IncidentReport saved = repository.save(entity);
            log.info("Lưu thành công sự cố với ID: {}", saved.getId());
            
            return saved;
        } catch (IllegalArgumentException e) {
            log.error("Lỗi xác thực dữ liệu (Defensive Validation): {}", e.getMessage(), e);
            throw e; // Kích hoạt rollback
        } catch (Exception e) {
            log.error("Lỗi không xác định trong quá trình ETL: {}", e.getMessage(), e);
            throw new RuntimeException("ETL Process failed", e);
        }
    }

    /**
     * Hàm helper loại bỏ markdown block (VD: ```json ... ```) để tránh lỗi Jackson Parse
     */
    private String cleanMarkdown(String raw) {
        if (raw == null) return null;
        return raw.replaceAll("(?s)^```(?:json)?(.*)```$", "$1").trim();
    }
}
