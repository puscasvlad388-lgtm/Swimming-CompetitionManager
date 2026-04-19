package model;

public class Inscriere extends Entity<Long> {
    private Long idParticipant;
    private Long idProba;

    public Inscriere(Long id, Long idParticipant, Long idProba) {
        setId(id);
        this.idParticipant = idParticipant;
        this.idProba = idProba;
    }

    public Long getIdParticipant() { return idParticipant; }
    public void setIdParticipant(Long idParticipant) { this.idParticipant = idParticipant; }
    public Long getIdProba() { return idProba; }
    public void setIdProba(Long idProba) { this.idProba = idProba; }
}