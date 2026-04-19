package model;

public class Participant extends Entity<Long> {
    private String nume;
    private Integer varsta;

    public Participant(Long id, String nume, Integer varsta) {
        setId(id);
        this.nume = nume;
        this.varsta = varsta;
    }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }
    public Integer getVarsta() { return varsta; }
    public void setVarsta(Integer varsta) { this.varsta = varsta; }
}