package tn.hemotn.lite.soap;

import jakarta.xml.ws.WebFault;

/** Fault SOAP : aucune poche ne porte ce numéro. Elle apparaît dans le WSDL. */
@WebFault(name = "PocheIntrouvable")
public class PocheIntrouvableFault extends Exception {

    public PocheIntrouvableFault(String message) {
        super(message);
    }
}