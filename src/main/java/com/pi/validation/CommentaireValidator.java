package validation;

import com.pi.entities.Commentaire;

public final class CommentaireValidator {
    public void validate(Commentaire c) {
        if (c == null) throw new com.pi.validation.ValidationException("Commentaire null.");
        if (c.getAvisId() <= 0) throw new com.pi.validation.ValidationException("Avis invalide.");
        if (c.getUserId() <= 0) throw new com.pi.validation.ValidationException("User invalide.");

        String contenu = s(c.getContenu());
        if (contenu.length() < 2 || contenu.length() > 2000) throw new com.pi.validation.ValidationException("Contenu: 2..2000.");
        c.setContenu(contenu);
    }

    private static String s(String v) { return v == null ? "" : v.trim(); }
}
