import java.util.List;

public class Filme {
	private int id;
	private String titulo;
	private List<String> generos;
	private String diretor;
	private int ano;

	public Filme(int id, String titulo, List<String> generos, String diretor, int ano) {
		this.id = id;
		this.titulo = titulo;
		this.generos = generos;
		this.diretor = diretor;
		this.ano = ano;
	}

	public int getId() {
		return id;
	}

	public String getTitulo() {
		return titulo;
	}

	public List<String> getGeneros() {
		return generos;
	}

	public String getDiretor() {
		return diretor;
	}

	public int getAno() {
		return ano;
	}
}