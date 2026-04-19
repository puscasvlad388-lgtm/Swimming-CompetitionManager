package validator;

import model.Participant;

public class ParticipantValidator implements Validator<Participant> {
    @Override
    public void validate(Participant entity) throws ValidationException {
        String erori = "";
        if (entity.getNume() == null || entity.getNume().trim().isEmpty()) {
            erori += "Numele nu poate fi vid! ";
        }
        if (entity.getVarsta() == null || entity.getVarsta() < 5 || entity.getVarsta() > 100) {
            erori += "Varsta trebuie sa fie intre 5 si 100 de ani!";
        }

        if (!erori.isEmpty()) {
            throw new ValidationException(erori);
        }
    }
}