package validator;

import model.Angajat;

public class AngajatValidator implements Validator<Angajat> {
    @Override
    public void validate(Angajat entity) throws ValidationException {
        if (entity.getUsername().isEmpty() || entity.getPassword().isEmpty()) {
            throw new ValidationException("Username-ul si parola nu pot fi goale!");
        }
    }
}