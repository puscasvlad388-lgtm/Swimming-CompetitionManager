package dto;

import java.io.Serializable;

public class ParticipantDTO implements Serializable {
    private Long idParticipant;
    private String nume;
    private Integer varsta;
    private Integer numarProbe;


    public ParticipantDTO(Long idParticipant, String nume, Integer varsta, Integer numarProbe) {
        this.idParticipant = idParticipant;
        this.nume = nume;
        this.varsta = varsta;
        this.numarProbe = numarProbe;
    }


    public Long getIdParticipant() {
        return idParticipant;
    }

    public String getNume() {
        return nume;
    }

    public Integer getVarsta() {
        return varsta;
    }

    public Integer getNumarProbe() {
        return numarProbe;
    }
}