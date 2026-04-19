package dto;
import java.io.Serializable;

public class ProbaDTO implements Serializable {
    private Long idProba;
    private Integer distanta;
    private String stil;
    private Integer numarParticipanti;

    public ProbaDTO(Long idProba, Integer distanta, String stil, Integer numarParticipanti) {
        this.idProba = idProba;
        this.distanta = distanta;
        this.stil = stil;
        this.numarParticipanti = numarParticipanti;
    }


    public Integer getDistanta() { return distanta; }
    public String getStil() { return stil; }
    public Integer getNumarParticipanti() { return numarParticipanti; }
    public Long getIdProba() { return idProba; }
    @Override
    public String toString() {
        return distanta + "m " + stil;
    }

}