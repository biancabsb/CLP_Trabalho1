import java.util.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.math.RoundingMode;

public class Main {
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		if (!sc.hasNextInt())
			return;

		int f = sc.nextInt();
		int a = sc.nextInt();
		sc.nextLine();

		SistemaRecomendacao sistema = new SistemaRecomendacao();

		for (int i = 0; i < f; i++) {
			String[] p = sc.nextLine().split(",");
			int id = Integer.parseInt(p[0].trim());
			String titulo = p[1].trim();
			List<String> generos = Arrays.asList(p[2].split(";"));
			String diretor = p[3].trim();
			int ano = Integer.parseInt(p[4].trim());
			sistema.adicionarFilme(new Filme(id, titulo, generos, diretor, ano));
		}

		for (int i = 0; i < a; i++) {
			String[] p = sc.nextLine().split(",");
			sistema.adicionarAvaliacao(new Avaliacao(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()),
					Integer.parseInt(p[2].trim())));
		}

		DecimalFormat df = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.US));
		df.setRoundingMode(RoundingMode.HALF_EVEN);

		while (sc.hasNextLine()) {
			String linha = sc.nextLine().trim();
			if (linha.isEmpty())
				continue;

			String[] partes = linha.split(" ");
			String comando = partes[0];

			System.out.println("--- " + linha + " ---");

			switch (comando) {
			case "FILMES_POR_GENERO":
				String genero = partes[1];
				for (Filme filme : sistema.filmesPorGenero(genero)) {
					System.out.println("- " + filme.getTitulo());
				}
				break;

			case "FILMES_DE_ANO_SUPERIOR":
				int ano = Integer.parseInt(partes[1]);
				for (Filme filme : sistema.filmesDeAnoSuperior(ano)) {
					System.out.println("- " + filme.getTitulo());
				}
				break;

			case "MEDIA_AVALIACOES":
				int idMedia = Integer.parseInt(partes[1]);
				System.out.println(df.format(sistema.mediaAvaliacoes(idMedia)));
				break;

			case "HATER":
				int idHater = Integer.parseInt(partes[1]);
				System.out.println(sistema.isUsuarioHater(idHater) ? "Sim" : "Nao");
				break;

			case "NAO_AVALIADOS":
				int idNaoAvaliados = Integer.parseInt(partes[1]);
				for (String titulo : sistema.filmesNaoAvaliados(idNaoAvaliados)) {
					System.out.println("- " + titulo);
				}
				break;

			case "DIRETORES_COMUNS":
				int idDir1 = Integer.parseInt(partes[1]);
				int idDir2 = Integer.parseInt(partes[2]);
				for (String d : sistema.diretoresComuns(idDir1, idDir2)) {
					System.out.println("- " + d);
				}
				break;

			case "RECOMENDAR":
				int idRecom = Integer.parseInt(partes[1]);
				String modo = partes[2];
				for (Filme filme : sistema.recomendar(idRecom, modo)) {
					System.out.println("- " + filme.getTitulo());
				}
				break;
			}
		}
		sc.close();
	}
}