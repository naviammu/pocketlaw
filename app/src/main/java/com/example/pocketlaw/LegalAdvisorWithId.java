package com.example.pocketlaw;

public class LegalAdvisorWithId {
    public LegalAdvisor advisor;
    public String docId;

    public LegalAdvisorWithId(LegalAdvisor advisor, String docId) {
        this.advisor = advisor;
        this.docId = docId;
    }
}
