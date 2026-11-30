package za.co.nmas.nmas.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.nmas.nmas.entity.AppUser;
import za.co.nmas.nmas.entity.PasswordResetOtp;
import za.co.nmas.nmas.repository.AppUserRepository;
import za.co.nmas.nmas.repository.PasswordResetOtpRepository;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PasswordResetService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS = 5;

    private final PasswordResetOtpRepository otpRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromAddress;

    public PasswordResetService(
            PasswordResetOtpRepository otpRepository,
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender) {

        this.otpRepository = otpRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    @Transactional
    public boolean generateOtp(String email) {

        Optional<AppUser> user = appUserRepository.findByEmail(email);

        if (user.isEmpty()) {
            return false;
        }

        if (fromAddress == null || fromAddress.isBlank()) {
            throw new IllegalStateException(
                    "Email service is not configured.");
        }

        String code = String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000));

        PasswordResetOtp otp = new PasswordResetOtp();
        otp.setEmail(email);
        otp.setOtp(passwordEncoder.encode(code));
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        otp.setAttempts(0);
        otp.setUsed(false);

        otpRepository.save(otp);

        try {
            sendOtpEmail(email, code);
        } catch (RuntimeException exception) {
            otp.setUsed(true);
            otpRepository.save(otp);

            throw new RuntimeException(
                    "Failed to send password reset email.",
                    exception);
        }

        return true;
    }

    private void sendOtpEmail(String toEmail, String code) {

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromAddress);
            helper.setTo(toEmail);
            helper.setSubject("NMAS Password Reset OTP");
            helper.setText(buildEmailBody(code), true);

            mailSender.send(message);

        } catch (MessagingException exception) {
            throw new RuntimeException(
                    "Failed to create password reset email.",
                    exception);
        }
    }

    private String buildEmailBody(String code) {

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:0;background:#F0FAF5;font-family:Arial,sans-serif;">
                  <div style="max-width:480px;margin:40px auto;background:white;border-radius:16px;
                              box-shadow:0 8px 30px rgba(0,0,0,0.08);overflow:hidden;">
                    <div style="background:#1C2B2B;padding:28px 32px;">
                      <h1 style="color:white;margin:0;font-size:24px;">NMAS</h1>
                      <p style="color:#94a3b8;margin:4px 0 0;font-size:13px;">National Medical Access System</p>
                    </div>
                    <div style="padding:32px;">
                      <h2 style="color:#1C2B2B;font-size:20px;margin:0 0 12px;">Password Reset Request</h2>
                      <p style="color:#64748b;font-size:14px;line-height:1.7;margin:0 0 24px;">
                        You requested to reset your NMAS password. Use the One-Time PIN below to proceed.
                        This PIN expires in <strong>15 minutes</strong>.
                      </p>
                      <div style="background:#F0FAF5;border:2px dashed #059669;border-radius:12px;
                                  padding:24px;text-align:center;margin-bottom:24px;">
                        <p style="color:#64748b;font-size:13px;margin:0 0 10px;">Your One-Time PIN</p>
                        <span style="font-size:40px;font-weight:bold;color:#059669;letter-spacing:12px;">%s</span>
                      </div>
                      <p style="color:#94a3b8;font-size:12px;line-height:1.7;margin:0;">
                        If you did not request a password reset, please ignore this email.
                        Your password will not change unless you complete the reset process.
                      </p>
                    </div>
                    <div style="background:#f8fafc;padding:16px 32px;border-top:1px solid #e2e8f0;">
                      <p style="color:#94a3b8;font-size:11px;margin:0;">
                        &copy; NMAS &mdash; National Medical Access System &middot; Authorised use only
                      </p>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(code);
    }

    @Transactional
    public boolean verifyOtp(String email, String code) {

        Optional<PasswordResetOtp> otp = otpRepository
                .findTopByEmailAndUsedFalseOrderByIdDesc(email);

        if (otp.isEmpty()) {
            return false;
        }

        PasswordResetOtp record = otp.get();

        if (record.getExpiresAt().isBefore(LocalDateTime.now())
                || record.getAttempts() >= MAX_ATTEMPTS) {

            record.setUsed(true);
            otpRepository.save(record);
            return false;
        }

        if (code == null
                || !code.matches("\\d{6}")
                || !passwordEncoder.matches(code, record.getOtp())) {

            record.setAttempts(record.getAttempts() + 1);

            if (record.getAttempts() >= MAX_ATTEMPTS) {
                record.setUsed(true);
            }

            otpRepository.save(record);
            return false;
        }

        return true;
    }

    @Transactional
    public boolean resetPassword(
            String email,
            String otp,
            String newPassword) {

        if (!verifyOtp(email, otp)) {
            return false;
        }

        AppUser user = appUserRepository.findByEmail(email)
                .orElse(null);

        if (user == null) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        appUserRepository.save(user);

        otpRepository.findTopByEmailAndUsedFalseOrderByIdDesc(email)
                .ifPresent(record -> {
                    record.setUsed(true);
                    otpRepository.save(record);
                });

        return true;
    }
}