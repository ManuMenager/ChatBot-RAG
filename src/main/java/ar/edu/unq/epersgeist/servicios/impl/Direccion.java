package ar.edu.unq.epersgeist.servicios.impl;

public enum Direccion {
    ASCENDENTE("ASC"),
    DESCENDENTE("DESC");

    private final String valorSQL;

    Direccion(String valorSQL){
        this.valorSQL = valorSQL;
    }

    public String getValorSQL(){
        return valorSQL;
    }
}
