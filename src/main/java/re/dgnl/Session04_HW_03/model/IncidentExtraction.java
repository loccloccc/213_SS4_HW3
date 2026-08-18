package re.dgnl.Session04_HW_03.model;

import java.util.regex.Pattern;

public record IncidentExtraction(
        String orderCode,
        String licensePlate,
        String incidentType,
        String urgency
) {
    // Regex cho biển số xe Việt Nam (VD: 29A-123.45)
    private static final Pattern LICENSE_PLATE_PATTERN = Pattern.compile("^[0-9]{2}[A-Z]-[0-9]{3}\\.[0-9]{2}$");

    public IncidentExtraction {
        // Lập trình phòng thủ: Kiểm tra thủ công ngay khi khởi tạo DTO
        if (orderCode == null || orderCode.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng (orderCode) không được để trống");
        }
        
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("Biển số xe (licensePlate) không được để trống");
        }
        
        if (!LICENSE_PLATE_PATTERN.matcher(licensePlate).matches()) {
            throw new IllegalArgumentException("Biển số xe không hợp lệ. Định dạng yêu cầu VD: 29A-123.45");
        }
        
        if (urgency != null) {
            try {
                Urgency.valueOf(urgency.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Mức độ khẩn cấp (urgency) phải là một trong: LOW, MEDIUM, HIGH, CRITICAL");
            }
        }
    }
}
