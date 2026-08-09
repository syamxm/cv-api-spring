package com.syamxm.cvapi.ats;

public class AtsPageNotFoundException extends RuntimeException {

    public AtsPageNotFoundException(int page) {
        super("No ATS resume page " + page);
    }
}
