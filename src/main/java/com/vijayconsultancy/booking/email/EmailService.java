package com.vijayconsultancy.booking.email;

import com.vijayconsultancy.booking.entity.InterviewSlot;
import com.vijayconsultancy.booking.exception.EmailSendException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * Email Service — sends booking confirmation emails.
 * Uses inline HTML template for professional design.
 */
@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.company.name}")
    private String companyName;

    @Value("${app.company.email}")
    private String companyEmail;

    @Value("${app.company.phone}")
    private String companyPhone;

    @Value("${app.company.address}")
    private String companyAddress;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Send booking confirmation email to candidate.
     * @Async makes this non-blocking so user gets response immediately.
     */
    @Async
    public void sendBookingConfirmationEmail(InterviewSlot slot) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, companyName);
            helper.setTo(slot.getCandidateEmail());
            helper.setSubject("✅ Interview Slot Confirmed — " + companyName);
            helper.setText(buildEmailHtml(slot), true);

            mailSender.send(message);
            logger.info("Booking confirmation email sent to: {}", slot.getCandidateEmail());

        } catch (Exception e) {
            logger.error("Failed to send email to {}: {}", slot.getCandidateEmail(), e.getMessage());
            throw new EmailSendException("Failed to send confirmation email", e);
        }
    }

    private String buildEmailHtml(InterviewSlot slot) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        String formattedDate = slot.getSlotDate().format(dateFormatter);
        String formattedTime = slot.getSlotTime().format(timeFormatter);
        String roundDisplay = slot.getRoundNumber().getDisplayName();

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8"/>
              <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
              <title>Interview Slot Confirmation</title>
            </head>
            <body style="margin:0;padding:0;background:#f0f4f8;font-family:'Segoe UI',Arial,sans-serif;">
              <table width="100%%" cellpadding="0" cellspacing="0" style="background:#f0f4f8;padding:40px 0;">
                <tr><td align="center">
                  <table width="600" cellpadding="0" cellspacing="0" style="background:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 8px 32px rgba(0,0,0,0.12);">

                    <!-- Header -->
                    <tr>
                      <td style="background:linear-gradient(135deg,#1a3a6b 0%%,#2563eb 50%%,#1d4ed8 100%%);padding:40px 40px 30px;text-align:center;">
                        <div style="background:rgba(255,255,255,0.15);border-radius:50%%;width:70px;height:70px;margin:0 auto 16px;display:flex;align-items:center;justify-content:center;">
                          <span style="font-size:36px;">🏢</span>
                        </div>
                        <h1 style="color:#ffffff;margin:0;font-size:26px;font-weight:700;letter-spacing:1px;">%s</h1>
                        <p style="color:#bfdbfe;margin:8px 0 0;font-size:14px;letter-spacing:2px;text-transform:uppercase;">Interview Slot Confirmation</p>
                      </td>
                    </tr>

                    <!-- Success Banner -->
                    <tr>
                      <td style="background:#dcfce7;padding:16px 40px;text-align:center;border-bottom:2px solid #86efac;">
                        <p style="margin:0;color:#166534;font-size:16px;font-weight:600;">
                          ✅ Your interview slot has been successfully booked!
                        </p>
                      </td>
                    </tr>

                    <!-- Greeting -->
                    <tr>
                      <td style="padding:32px 40px 16px;">
                        <h2 style="color:#1e3a5f;margin:0 0 8px;font-size:20px;">Dear %s,</h2>
                        <p style="color:#64748b;margin:0;font-size:15px;line-height:1.6;">
                          We are pleased to confirm your interview booking. Please find the details below.
                        </p>
                      </td>
                    </tr>

                    <!-- Slot Details Card -->
                    <tr>
                      <td style="padding:8px 40px 24px;">
                        <table width="100%%" cellpadding="0" cellspacing="0" style="background:linear-gradient(135deg,#eff6ff,#dbeafe);border-radius:12px;border:1px solid #bfdbfe;overflow:hidden;">
                          <tr>
                            <td style="padding:20px 24px;border-bottom:1px solid #bfdbfe;">
                              <p style="margin:0;color:#1e40af;font-size:11px;font-weight:700;letter-spacing:2px;text-transform:uppercase;">📅 Interview Schedule</p>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:20px 24px;">
                              <table width="100%%" cellpadding="0" cellspacing="0">
                                <tr>
                                  <td style="padding:8px 0;">
                                    <span style="color:#64748b;font-size:13px;font-weight:600;text-transform:uppercase;letter-spacing:1px;">Date</span><br/>
                                    <span style="color:#1e293b;font-size:16px;font-weight:700;">%s</span>
                                  </td>
                                </tr>
                                <tr>
                                  <td style="padding:8px 0;border-top:1px solid #bfdbfe;">
                                    <span style="color:#64748b;font-size:13px;font-weight:600;text-transform:uppercase;letter-spacing:1px;">Time</span><br/>
                                    <span style="color:#1e293b;font-size:16px;font-weight:700;">%s</span>
                                  </td>
                                </tr>
                                <tr>
                                  <td style="padding:8px 0;border-top:1px solid #bfdbfe;">
                                    <span style="color:#64748b;font-size:13px;font-weight:600;text-transform:uppercase;letter-spacing:1px;">Round</span><br/>
                                    <span style="color:#1e293b;font-size:16px;font-weight:700;">%s</span>
                                  </td>
                                </tr>
                              </table>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>

                    <!-- Important Notes -->
                    <tr>
                      <td style="padding:0 40px 24px;">
                        <table width="100%%" cellpadding="0" cellspacing="0" style="background:#fefce8;border-radius:12px;border:1px solid #fde68a;">
                          <tr>
                            <td style="padding:20px 24px;">
                              <p style="margin:0 0 12px;color:#92400e;font-size:13px;font-weight:700;letter-spacing:1px;text-transform:uppercase;">⚠️ Important Instructions</p>
                              <ul style="margin:0;padding:0 0 0 20px;color:#78350f;font-size:14px;line-height:2;">
                                <li>Please <strong>call us after booking</strong> to confirm your attendance.</li>
                                <li>Please <strong>arrive early</strong> (at least 15 minutes before your slot).</li>
                                <li>Carry a copy of your <strong>resume and ID proof</strong>.</li>
                                <li>All the best for your interview! 🌟</li>
                              </ul>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>

                    <!-- Location -->
                    <tr>
                      <td style="padding:0 40px 24px;">
                        <table width="100%%" cellpadding="0" cellspacing="0" style="background:#f8fafc;border-radius:12px;border:1px solid #e2e8f0;">
                          <tr>
                            <td style="padding:20px 24px;">
                              <p style="margin:0 0 12px;color:#475569;font-size:13px;font-weight:700;letter-spacing:1px;text-transform:uppercase;">📍 Interview Location</p>
                              <p style="margin:0;color:#334155;font-size:14px;line-height:1.8;">%s</p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>

                    <!-- Contact -->
                    <tr>
                      <td style="padding:0 40px 32px;">
                        <table width="100%%" cellpadding="0" cellspacing="0" style="background:#eff6ff;border-radius:12px;border:1px solid #bfdbfe;">
                          <tr>
                            <td style="padding:20px 24px;">
                              <p style="margin:0 0 12px;color:#1e40af;font-size:13px;font-weight:700;letter-spacing:1px;text-transform:uppercase;">📞 Contact Us</p>
                              <p style="margin:0;color:#1e3a5f;font-size:14px;">Phone: <strong>%s</strong></p>
                              <p style="margin:4px 0 0;color:#1e3a5f;font-size:14px;">Email: <strong>%s</strong></p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>

                    <!-- Footer -->
                    <tr>
                      <td style="background:#1e3a5f;padding:24px 40px;text-align:center;">
                        <p style="margin:0;color:#93c5fd;font-size:13px;">This is an automated email. Please do not reply directly to this message.</p>
                        <p style="margin:8px 0 0;color:#bfdbfe;font-size:14px;font-weight:600;">© 2026 %s. All rights reserved.</p>
                      </td>
                    </tr>

                  </table>
                </td></tr>
              </table>
            </body>
            </html>
            """.formatted(
                companyName,
                slot.getCandidateName(),
                formattedDate,
                formattedTime,
                roundDisplay,
                companyAddress,
                companyPhone,
                companyEmail,
                companyName
            );
    }
}
