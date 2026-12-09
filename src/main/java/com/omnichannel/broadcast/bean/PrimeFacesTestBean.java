
package com.omnichannel.broadcast.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("primeFacesTestBean")
@RequestScoped
public class PrimeFacesTestBean {

    public void testPrimeFaces() {

        FacesContext.getCurrentInstance().addMessage(
            null,
            new FacesMessage(
                FacesMessage.SEVERITY_INFO,
                "SUCCESS",
                "PrimeFaces berhasil berjalan di WildFly 41!"
            )
        );
    }
}
