package com.ttknp.springmailsenderverificationapplythreads.service;

import com.ttknp.springmailsenderverificationapplythreads.entities.ResRegister;
import com.ttknp.springmailsenderverificationapplythreads.entities.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final JdbcTemplate jdbcTemplate;
    private final JavaMailSender javaMailSender;
    private final String FROM_SMTP = "thitikorn.nupan36@gmail.com";
    private final String FROM_PERSONAL = "THITIKORN SDE. (OWN BOT)";

    @Autowired
    public UserService(JdbcTemplate jdbcTemplate, JavaMailSender javaMailSender) {
        this.jdbcTemplate = jdbcTemplate;
        this.javaMailSender = javaMailSender;
    }

    public ResRegister registerAndSendVerifyMail(User user, String siteURL) {
        long startTime = System.nanoTime();
        ResRegister resRegister = new ResRegister();
        user.setUid(generateUUIDString(4));
        user.setVerifyCode(generateUUIDString(64));
        user.setVerify(false);
        // the thread can be run by creating an instance of the class and call its start() method
        // state as NEW
        HelperSendEmail helperSendEmail = new HelperSendEmail("tsm1",user,siteURL);
        // log.debug("user = {}", user);
        int resultUpdate = insertOrUpdateUser("insert into h2_login_demo_1.users (uid, full_name, email, verify, verify_code) values (?,?,?,?,?);", user.getUid(), user.getFullName(), user.getEmail(), user.getVerify(), user.getVerifyCode());
        boolean status , verify = false;
        if (resultUpdate == 1) {
            log.debug("User registered successfully then next step is verifying email");
            // start() - begins execution each threads
            // state as RUNNABLE after done will be state as TERMINATED
            helperSendEmail.start(); // so after this line work , logic below continue run , no need to wait response of email
            status = true;
        } else {
            log.error("User registration failed");
            status = false;
        }
        resRegister.setVerify(verify);
        resRegister.setStatus(status);
        long endTime = System.nanoTime();
        long duration = (endTime - startTime);
        long durationInMs = duration / 1000000;
        log.debug("durationInMs => {}",durationInMs); // durationInMs => 23
        return resRegister;
    }

    public ResRegister verifyEmailByCode(String code) {
        /*User user = insertOrUpdateUser("select * from h2_login_demo_1.users where verify_code = ?;",
                new Object[]{code},
                (resultSet, rowNum) -> new User(resultSet.getString("UID"), resultSet.getString("FULL_NAME"), resultSet.getString("EMAIL"), resultSet.getBoolean("VERIFY"), resultSet.getString("VERIFY_CODE")));*/
        ResRegister resRegister = new ResRegister();
        boolean status = true , verify ;
        try {
            User user = insertOrUpdateUser("select * from h2_login_demo_1.users where verify_code = ?;",
                    new Object[]{code},
                    new BeanPropertyRowMapper<>(User.class));
            log.debug("user = {}", user);
            int resultUpdate = insertOrUpdateUser("update h2_login_demo_1.users  set verify = true where verify_code = ?;", code);
            if (resultUpdate == 1) {
                log.debug("User verified successfully");
                verify = true;
            }
            else {
                log.error("User verification failed");
                verify = false;
            }
        } catch (EmptyResultDataAccessException emptyResultDataAccessException) {
            // case user is empty
            verify = false;
            status = false;

        }
        resRegister.setVerify(verify);
        resRegister.setStatus(status);
        return resRegister;
    }

    public List<User> getUsers() {
        return selectUser("select * from h2_login_demo_1.users;",null,new BeanPropertyRowMapper<>(User.class));
    }

    // ***** Helpers *****

    // Send Email
    private class HelperSendEmail extends Thread {
        private User user;
        private String siteURL;

        public HelperSendEmail(String threadName, User user, String siteURL) {
            super(threadName); // setName() via constructor
            this.user = user;
            this.siteURL = siteURL;
        }

        private void sendVerificationEmail(User user, String siteURL) {
            String subject = "Please verify your registration";
            StringBuilder content = new StringBuilder();
            content.append("Dear [[name]],<br>")
                    .append("Please click the link below to verify your registration:<br>")
                    .append("<h3><a href=\"[[URL]]\" target=\"_self\">VERIFY</a></h3>")
                    .append("Thank you,<br>")
                    .append(FROM_PERSONAL);
            // api/user/register/verify?code=7462ceae01814d2e8fe047a049f28ed869c17fa1fd394ea3ba4b157f48b85144 req for verify email
            String verifyURL = siteURL + "/verify?code=" + user.getVerifyCode();
            replaceAll(content, "[[name]]", user.getFullName());
            replaceAll(content, "[[URL]]", verifyURL);
            try {
                MimeMessage message = javaMailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message);
                helper.setFrom(FROM_SMTP, FROM_PERSONAL);
                helper.setTo(user.getEmail());
                helper.setSubject(subject);
                helper.setText(content.toString(), true);
                javaMailSender.send(message);
            } catch (MessagingException | UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public void run() {
            // run() works after call start()
            sendVerificationEmail(user,siteURL);
        }
    }

    // Query For DML
    private int insertOrUpdateUser(String sql, Object... params) {
        return jdbcTemplate.update(sql, params);
    }
    private User insertOrUpdateUser(String sql,Object[] args, RowMapper<User> rowMapper) {
        return jdbcTemplate.queryForObject(sql, args,rowMapper);
    }
    private List<User> selectUser(String sql, Object[] args, RowMapper<User> rowMapper) {
        return jdbcTemplate.query(sql, args,rowMapper);
    }

    // Gen UUID
    private static String generateUUIDString(int length) {
        StringBuilder sb = new StringBuilder();
        while (sb.length() < length) { // A single UUID string (after replacement) is 32 characters long
            sb.append(UUID.randomUUID().toString().replace("-", ""));
        }
        return sb.substring(0, length);
    }

    // Replace String
    private static void replaceAll(StringBuilder builder, String from, String to) {
        int index = builder.indexOf(from);
        while (index != -1) {
            builder.replace(index, index + from.length(), to);
            index += to.length(); // Adjust index to continue searching after the replacement
            index = builder.indexOf(from, index);
        }
    }
}
