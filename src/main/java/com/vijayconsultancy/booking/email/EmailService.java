package com.vijayconsultancy.booking.email;

import com.vijayconsultancy.booking.entity.InterviewSlot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Email Service using Brevo (Sendinblue) HTTP API
 * Works on Render free tier — no SMTP, no domain verification needed
 * Free tier: 300 emails/day
 */
@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${brevo.api.key}")
    private String brevoApiKey;

    @Value("${brevo.from.email}")
    private String fromEmail;

    @Value("${app.company.name}")
    private String companyName;

    @Value("${app.company.phone}")
    private String companyPhone;

    @Value("${app.company.email}")
    private String companyEmail;

    @Value("${app.company.address}")
    private String companyAddress;

    @Async("emailExecutor")
    public void sendBookingConfirmationEmail(InterviewSlot slot) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", brevoApiKey);   // Brevo uses api-key header

            Map<String, Object> body = Map.of(
                    "sender",      Map.of("name", companyName, "email", fromEmail),
                    "to",          List.of(Map.of(
                            "email", slot.getCandidateEmail(),
                            "name",  slot.getCandidateName()
                    )),
                    "replyTo",     Map.of("email", companyEmail, "name", companyName),
                    "subject",     "✅ Interview Slot Confirmed — " + companyName,
                    "htmlContent", buildEmailHtml(slot)
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(BREVO_API_URL, request, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Email sent successfully to: {}", slot.getCandidateEmail());
            } else {
                logger.error("Brevo API error: {} - {}", response.getStatusCode(), response.getBody());
            }

        } catch (Exception e) {
            logger.error("Failed to send email to {}: {}", slot.getCandidateEmail(), e.getMessage());
            // Non-critical — booking already saved, just log the failure
        }
    }

    private String buildEmailHtml(InterviewSlot slot) {
        String formattedDate = slot.getSlotDate()
                .format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"));
        String formattedTime = slot.getSlotTime()
                .format(DateTimeFormatter.ofPattern("hh:mm a"));
        String roundDisplay = slot.getRoundNumber().getDisplayName();

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head><meta charset="UTF-8"/></head>
            <body style="margin:0;padding:0;background:#f0f4f8;font-family:'Segoe UI',Arial,sans-serif;">
              <table width="100%%" cellpadding="0" cellspacing="0" style="background:#f0f4f8;padding:40px 0;">
                <tr><td align="center">
                  <table width="600" cellpadding="0" cellspacing="0"
                    style="background:#fff;border-radius:16px;overflow:hidden;box-shadow:0 8px 32px rgba(0,0,0,0.12);">

                    <tr>
                      <td style="background:linear-gradient(135deg,#1a3a6b,#2563eb);padding:40px;text-align:center;">
                        <h1 style="color:#fff;margin:0;font-size:26px;">%s</h1>
                        <p style="color:#bfdbfe;margin:8px 0 0;letter-spacing:2px;text-transform:uppercase;font-size:13px;">
                          Interview Slot Confirmation
                        </p>
                      </td>
                    </tr>

                    <tr>
                      <td style="background:#dcfce7;padding:16px 40px;text-align:center;border-bottom:2px solid #86efac;">
                        <p style="margin:0;color:#166534;font-size:16px;font-weight:600;">
                          ✅ Your interview slot has been successfully booked!
                        </p>
                      </td>
                    </tr>

                    <tr>
                      <td style="padding:32px 40px 16px;">
                        <h2 style="color:#1e3a5f;margin:0 0 8px;">Dear %s,</h2>
                        <p style="color:#64748b;margin:0;font-size:15px;">
                          We are pleased to confirm your interview booking. Please find your details below.
                        </p>
                      </td>
                    </tr>

                    <tr>
                      <td style="padding:8px 40px 24px;">
                        <table width="100%%" style="background:#eff6ff;border-radius:12px;border:1px solid #bfdbfe;">
                          <tr><td style="padding:20px 24px;">
                            <table width="100%%">
                              <tr><td style="padding:8px 0;border-bottom:1px solid #bfdbfe;">
                                <span style="color:#64748b;font-size:12px;font-weight:700;text-transform:uppercase;">📅 Date</span><br/>
                                <span style="color:#1e293b;font-size:16px;font-weight:700;">%s</span>
                              </td></tr>
                              <tr><td style="padding:8px 0;border-bottom:1px solid #bfdbfe;">
                                <span style="color:#64748b;font-size:12px;font-weight:700;text-transform:uppercase;">🕐 Time</span><br/>
                                <span style="color:#1e293b;font-size:16px;font-weight:700;">%s</span>
                              </td></tr>
                              <tr><td style="padding:8px 0;">
                                <span style="color:#64748b;font-size:12px;font-weight:700;text-transform:uppercase;">🎯 Round</span><br/>
                                <span style="color:#1e293b;font-size:16px;font-weight:700;">%s</span>
                              </td></tr>
                            </table>
                          </td></tr>
                        </table>
                      </td>
                    </tr>

                    <tr>
                      <td style="padding:0 40px 24px;">
                        <table width="100%%" style="background:#fefce8;border-radius:12px;border:1px solid #fde68a;">
                          <tr><td style="padding:20px 24px;">
                            <p style="margin:0 0 10px;color:#92400e;font-size:13px;font-weight:700;text-transform:uppercase;">⚠️ Important Instructions</p>
                            <ul style="margin:0;padding:0 0 0 18px;color:#78350f;font-size:14px;line-height:2;">
                              <li>Please <strong>call us after booking</strong> to confirm your attendance.</li>
                              <li>Please <strong>arrive 15 minutes early</strong> on the interview day.</li>
                              <li>Carry a copy of your <strong>resume and ID proof</strong>.</li>
                              <li><strong>All the best for your interview!</strong> 🌟</li>
                            </ul>
                          </td></tr>
                        </table>
                      </td>
                    </tr>

                    <tr>
                      <td style="padding:0 40px 24px;">
                        <table width="100%%" style="background:#f8fafc;border-radius:12px;border:1px solid #e2e8f0;">
                          <tr><td style="padding:20px 24px;">
                            <p style="margin:0 0 8px;color:#475569;font-size:13px;font-weight:700;text-transform:uppercase;">📍 Interview Location</p>
                            <p style="margin:0;color:#334155;font-size:14px;line-height:1.8;">%s</p>
                          </td></tr>
                        </table>
                      </td>
                    </tr>

                    <tr>
                      <td style="padding:0 40px 32px;">
                        <table width="100%%" style="background:#eff6ff;border-radius:12px;border:1px solid #bfdbfe;">
                          <tr><td style="padding:20px 24px;">
                            <p style="margin:0 0 8px;color:#1e40af;font-size:13px;font-weight:700;text-transform:uppercase;">📞 Contact Us</p>
                            <p style="margin:0;color:#1e3a5f;font-size:14px;">Phone: <strong>%s</strong></p>
                            <p style="margin:4px 0 0;color:#1e3a5f;font-size:14px;">Email: <strong>%s</strong></p>
                          </td></tr>
                        </table>
                      </td>
                    </tr>

                    <tr>
                      <td style="background:#1e3a5f;padding:24px 40px;text-align:center;">
                        <p style="margin:0;color:#93c5fd;font-size:13px;">This is an automated email. Please do not reply directly.</p>
                        <p style="margin:8px 0 0;color:#bfdbfe;font-size:14px;font-weight:600;">© 2026 %s. All rights reserved.</p>
                      </td>
                    </tr>

                  </table>
                </td></tr>
              </table>
            </body>
            </html>
            """.formatted(
                companyName, slot.getCandidateName(),
                formattedDate, formattedTime, roundDisplay,
                companyAddress, companyPhone, companyEmail, companyName
        );
    }
}