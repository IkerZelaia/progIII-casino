package db;

public class db_player {
    private int id;
    private String nombre;
    private int saldo;

    public db_player(int id, String nombre, int saldo) {
        this.id = id;
        this.nombre = nombre;
        this.saldo = saldo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public int getSaldo() { return saldo; }
    public void setSaldo(int saldo) { this.saldo = saldo; }
}