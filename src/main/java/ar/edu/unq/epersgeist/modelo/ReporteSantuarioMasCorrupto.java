package ar.edu.unq.epersgeist.modelo;

public class ReporteSantuarioMasCorrupto {

    private String nombreSantuario;
    private Medium mediumConMasDemonios;
    private long totalDemonios;
    private long totalDemoniosLibres;

    public ReporteSantuarioMasCorrupto(String nombreSantuario, Medium mediumConMasDemonios,
                                       long totalDemonios, long totalDemoniosLibres) {
        this.nombreSantuario = nombreSantuario;
        this.mediumConMasDemonios = mediumConMasDemonios;
        this.totalDemonios = totalDemonios;
        this.totalDemoniosLibres = totalDemoniosLibres;
    }


    public String getNombreSantuario() {
        return nombreSantuario;
    }

    public long getTotalDemonios() {
        return totalDemonios;
    }

    public long getTotalDemoniosLibres() {
        return totalDemoniosLibres;
    }

    public Medium getMediumConMasDemonios() {
        return mediumConMasDemonios;
    }
}
