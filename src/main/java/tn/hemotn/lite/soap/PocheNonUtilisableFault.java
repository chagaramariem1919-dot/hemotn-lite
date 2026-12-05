package tn.hemotn.lite.soap;

import jakarta.xml.ws.WebFault;

/** Fault SOAP : la poche est expirée ou déjà utilisée (règle 2). Elle apparaît dans le WSDL. */
@WebFault(name = "PocheNonUtilisable")
public class PocheNonUtilisableFault extends Exception {

    public PocheNonUtilisableFault(String message) {
        super(message);
    }
}