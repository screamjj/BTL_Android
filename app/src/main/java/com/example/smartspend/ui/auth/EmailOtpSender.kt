package com.example.smartspend.ui.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object EmailOtpSender {
    // ĐIỀN GMAIL VÀ 16 KÝ TỰ APP PASSWORD CỦA BẠN VÀO ĐÂY (viết liền không dấu cách)
    private const val SENDER_EMAIL = "minhng1122005@gmail.com"
    private const val SENDER_APP_PASSWORD = "ypwp wziw kccv turx"

    suspend fun sendOtpEmail(recipientEmail: String, otpCode: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val props = Properties().apply {
                    put("mail.smtp.host", "smtp.gmail.com")
                    put("mail.smtp.socketFactory.port", "465")
                    put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
                    put("mail.smtp.auth", "true")
                    put("mail.smtp.port", "465")
                }

                val session = Session.getInstance(props, object : Authenticator() {
                    override fun getPasswordAuthentication(): PasswordAuthentication {
                        return PasswordAuthentication(SENDER_EMAIL, SENDER_APP_PASSWORD)
                    }
                })

                val message = MimeMessage(session).apply {
                    setFrom(InternetAddress(SENDER_EMAIL, "SmartSpend App"))
                    setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail))
                    subject = "SmartSpend - Mã xác thực đăng nhập của bạn: $otpCode"
                    setText(
                        """
                        Xin chào,
                        
                        Mã xác thực OTP để đăng nhập vào ứng dụng SmartSpend của bạn là: $otpCode
                        
                        Mã có hiệu lực trong vòng 5 phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.
                        
                        Trân trọng,
                        Đội ngũ SmartSpend
                        """.trimIndent(),
                        "UTF-8"
                    )
                }

                Transport.send(message)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(Exception("Không thể gửi email: ${e.localizedMessage ?: "Kiểm tra lại kết nối mạng hoặc App Password"}"))
            }
        }
}
