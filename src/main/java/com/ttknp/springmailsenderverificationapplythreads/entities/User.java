package com.ttknp.springmailsenderverificationapplythreads.entities;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "users")
public class User {

    private String uid;
    @Column(value = "full_name")
    private String fullName;
    private String email;
    private Boolean verify;
    @Column(value = "verify_code")
    private String verifyCode;

    public User() {
    }

    public User(String uid, String fullName, String email, Boolean verify, String verifyCode) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.verify = verify;
        this.verifyCode = verifyCode;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getVerify() {
        return verify;
    }

    public void setVerify(Boolean verify) {
        this.verify = verify;
    }

    public String getVerifyCode() {
        return verifyCode;
    }

    public void setVerifyCode(String verifyCode) {
        this.verifyCode = verifyCode;
    }

    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("User{");
        sb.append("uid='").append(uid).append('\'');
        sb.append(", fullName='").append(fullName).append('\'');
        sb.append(", email='").append(email).append('\'');
        sb.append(", verify=").append(verify);
        sb.append(", verifyCode='").append(verifyCode).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
