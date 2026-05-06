package com.ttknp.springmailsenderverificationapplythreads.entities;

public class ResRegister {
    private Boolean status;
    private Boolean verify;

    public ResRegister(Boolean status, Boolean verify) {
        this.status = status;
        this.verify = verify;
    }

    public ResRegister() {
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public Boolean getVerify() {
        return verify;
    }

    public void setVerify(Boolean verify) {
        this.verify = verify;
    }

}
