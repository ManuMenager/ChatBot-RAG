package ar.edu.unq.epersgeist.modelo;

public enum TipoUbicacion {
    CEMENTERIO {
        public Ubicacion crear() { return new Cementerio(); }
    },
    SANTUARIO {
        public Ubicacion crear() { return new Santuario(); }
    };

    public abstract Ubicacion crear();
}
