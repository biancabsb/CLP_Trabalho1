public class Avaliacao {
	private int idUsuario;
	private int idFilme;
	private int nota;

	public Avaliacao(int idUsuario, int idFilme, int nota) {
		this.idUsuario = idUsuario;
		this.idFilme = idFilme;
		this.nota = nota;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public int getIdFilme() {
		return idFilme;
	}

	public int getNota() {
		return nota;
	}
}