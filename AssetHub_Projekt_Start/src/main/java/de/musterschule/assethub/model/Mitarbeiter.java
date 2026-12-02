package de.musterschule.assethub.model;

public class Mitarbeiter implements Exportierbar {

    private final String personalnr;
    private final String name;
    private final String abteilung;

    public Mitarbeiter(String personalnr, String name, String abteilung) {
        this.personalnr = personalnr;
        this.name = name;
        this.abteilung = abteilung;
    }

    public String getPersonalnr() {
        return personalnr;
    }

    public String getName() {
        return name;
    }

    public String getAbteilung() {
        return abteilung;
    }

    @Override
    public String csvKopfzeile() {
        return String.join(TRENNZEICHEN, "personalnr", "name", "abteilung");
    }

    @Override
    public String csvDatenzeile() {
        return String.join(TRENNZEICHEN, personalnr, name, abteilung);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Mitarbeiter other)) {
            return false;
        }
        return personalnr.equals(other.personalnr);
    }

    @Override
    public int hashCode() {
        return personalnr.hashCode();
    }

    @Override
    public String toString() {
        return name + " (" + abteilung + ")";
    }
}
