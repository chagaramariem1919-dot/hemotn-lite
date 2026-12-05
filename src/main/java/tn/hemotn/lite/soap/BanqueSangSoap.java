package tn.hemotn.lite.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.hemotn.lite.model.Poche;
import tn.hemotn.lite.service.PocheService;

/**
 * Service web SOAP de HemoTN Lite (échanges officiels entre centres).
 * Il ne contient aucune règle : il appelle PocheService et traduit les erreurs en faults SOAP.
 */
@WebService(name = "BanqueSang",
        serviceName = "BanqueSangService",
        targetNamespace = "http://hemotn.tn/soap")
public class BanqueSangSoap {

    private final PocheService service = new PocheService();

    /** Renvoie la fiche d'une poche à partir de son numéro. */
    @WebMethod(operationName = "verifierPoche")
    @WebResult(name = "poche")
    public InfoPoche verifierPoche(@WebParam(name = "numero") String numero) throws PocheIntrouvableFault {
        Poche p = service.trouverParNumero(numero);
        if (p == null) {
            throw new PocheIntrouvableFault("Aucune poche avec le numéro " + numero);
        }
        return InfoPoche.depuis(p, service.estUtilisable(p));
    }

    /** Règle 1 : un groupe donneur est-il compatible avec un groupe receveur ? */
    @WebMethod(operationName = "verifierCompatibilite")
    @WebResult(name = "compatible")
    public boolean verifierCompatibilite(@WebParam(name = "groupeDonneur") String groupeDonneur,
                                         @WebParam(name = "groupeReceveur") String groupeReceveur) {
        return service.estCompatible(groupeDonneur, groupeReceveur);
    }

    /** Transfère une poche utilisable vers un autre centre (identifié par son code). */
    @WebMethod(operationName = "transfererPoche")
    @WebResult(name = "poche")
    public InfoPoche transfererPoche(@WebParam(name = "numero") String numero,
                                     @WebParam(name = "centreDestination") String centreDestination)
            throws PocheIntrouvableFault, PocheNonUtilisableFault {
        Poche p = service.trouverParNumero(numero);
        if (p == null) {
            throw new PocheIntrouvableFault("Aucune poche avec le numéro " + numero);
        }
        if (!service.estUtilisable(p)) {
            throw new PocheNonUtilisableFault("La poche " + numero + " est expirée ou déjà utilisée");
        }
        Poche transferee = service.transferer(numero, centreDestination);
        return InfoPoche.depuis(transferee, service.estUtilisable(transferee));
    }
}