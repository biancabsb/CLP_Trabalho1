import java.util.*;

public class SistemaRecomendacao {
	private Map<Integer, Filme> mapaFilmes = new HashMap<>();
	private List<Filme> catalogoOriginal = new ArrayList<>();
	private Map<Integer, List<Avaliacao>> avaliacoesPorUsuario = new HashMap<>();

	private Map<String, List<Filme>> indicePorGenero = new HashMap<>();

	public void adicionarFilme(Filme f) {
		mapaFilmes.put(f.getId(), f);
		catalogoOriginal.add(f);

		for (String genero : f.getGeneros()) {
			indicePorGenero.computeIfAbsent(genero, k -> new ArrayList<>()).add(f);
		}
	}

	public void adicionarAvaliacao(Avaliacao a) {
		avaliacoesPorUsuario.computeIfAbsent(a.getIdUsuario(), k -> new ArrayList<>()).add(a);
	}

	public List<Filme> filmesPorGenero(String genero) {
		return indicePorGenero.getOrDefault(genero, Collections.emptyList());
	}

	public List<Filme> filmesDeAnoSuperior(int ano) {
		List<Filme> resultado = new ArrayList<>();
		for (Filme f : catalogoOriginal) {
			if (f.getAno() > ano) {
				resultado.add(f);
			}
		}
		return resultado;
	}

	public double mediaAvaliacoes(int uid) {
		List<Avaliacao> avs = avaliacoesPorUsuario.get(uid);
		if (avs == null || avs.isEmpty())
			return 0.0;
		long soma = 0;
		for (Avaliacao a : avs)
			soma += a.getNota();
		return (double) soma / avs.size();
	}

	public boolean isUsuarioHater(int uid) {
		List<Avaliacao> avs = avaliacoesPorUsuario.get(uid);
		if (avs == null)
			return false;
		int n1 = 0, n5 = 0;
		for (Avaliacao a : avs) {
			if (a.getNota() == 1)
				n1++;
			else if (a.getNota() == 5)
				n5++;
		}
		return n1 > n5;
	}

	public List<String> filmesNaoAvaliados(int uid) {
		Set<Integer> idsAvaliados = new HashSet<>();
		List<Avaliacao> avs = avaliacoesPorUsuario.get(uid);
		if (avs != null) {
			for (Avaliacao a : avs)
				idsAvaliados.add(a.getIdFilme());
		}

		List<String> titulos = new ArrayList<>();
		for (Filme f : catalogoOriginal) {
			if (!idsAvaliados.contains(f.getId())) {
				titulos.add(f.getTitulo());
			}
		}
		Collections.sort(titulos);
		return titulos;
	}

	public List<String> diretoresComuns(int id1, int id2) {
		Set<String> d1 = getDiretoresAvaliados(id1);
		Set<String> d2 = getDiretoresAvaliados(id2);
		d1.retainAll(d2); // Interseção eficiente [cite: 27]
		List<String> lista = new ArrayList<>(d1);
		Collections.sort(lista);
		return lista;
	}

	private Set<String> getDiretoresAvaliados(int uid) {
		Set<String> diretores = new HashSet<>();
		List<Avaliacao> avs = avaliacoesPorUsuario.get(uid);
		if (avs != null) {
			for (Avaliacao a : avs) {
				Filme f = mapaFilmes.get(a.getIdFilme());
				if (f != null)
					diretores.add(f.getDiretor());
			}
		}
		return diretores;
	}

	public List<Filme> recomendar(int uid, String modo) {
		List<Avaliacao> notasAlvo = avaliacoesPorUsuario.getOrDefault(uid, Collections.emptyList());
		if (notasAlvo.isEmpty())
			return Collections.emptyList();

		Set<Integer> alvoVistos = new HashSet<>();
		Set<Integer> alvoMaiorIgual4 = new HashSet<>();
		Set<String> diretoresOdiados = new HashSet<>();
		Map<String, Integer> contagemGeneros = new HashMap<>();

		for (Avaliacao a : notasAlvo) {
			alvoVistos.add(a.getIdFilme());
			if (a.getNota() >= 4)
				alvoMaiorIgual4.add(a.getIdFilme());

			Filme f = mapaFilmes.get(a.getIdFilme());
			if (f != null) {
				if (a.getNota() == 1)
					diretoresOdiados.add(f.getDiretor());
				for (String g : f.getGeneros()) {
					contagemGeneros.put(g, contagemGeneros.getOrDefault(g, 0) + 1);
				}
			}
		}

		String genFavorito = "";
		int max = -1;
		for (Map.Entry<String, Integer> e : contagemGeneros.entrySet()) {
			if (e.getValue() > max) {
				max = e.getValue();
				genFavorito = e.getKey();
			} else if (e.getValue() == max) {
				if (genFavorito.isEmpty() || e.getKey().compareTo(genFavorito) < 0) {
					genFavorito = e.getKey();
				}
			}
		}

		Set<Integer> vizinhos = new HashSet<>();
		for (Map.Entry<Integer, List<Avaliacao>> entry : avaliacoesPorUsuario.entrySet()) {
			int outroId = entry.getKey();
			if (outroId == uid)
				continue;

			if (modo.equals("RESTRITO")) {
				int emComum = 0;
				for (Avaliacao a : entry.getValue()) {
					if (a.getNota() >= 4 && alvoMaiorIgual4.contains(a.getIdFilme()))
						emComum++;
				}
				if (emComum >= 3)
					vizinhos.add(outroId);

			} else if (modo.equals("TOLERANTE")) {
				for (Avaliacao a : entry.getValue()) {
					if (alvoVistos.contains(a.getIdFilme())) {
						vizinhos.add(outroId);
						break;
					}
				}

			} else if (modo.equals("ESPECIALIDADE")) {
				for (Avaliacao a : entry.getValue()) {
					Filme f = mapaFilmes.get(a.getIdFilme());
					if (a.getNota() >= 4 && f != null && f.getGeneros().contains(genFavorito)) {
						vizinhos.add(outroId);
						break;
					}
				}
			}
		}

		Map<Integer, List<Integer>> notasCandidatos = new HashMap<>();
		int notaMin = modo.equals("TOLERANTE") ? 5 : 4;

		for (Integer vId : vizinhos) {
			for (Avaliacao a : avaliacoesPorUsuario.get(vId)) {
				if (a.getNota() >= notaMin && !alvoVistos.contains(a.getIdFilme())) {
					notasCandidatos.computeIfAbsent(a.getIdFilme(), k -> new ArrayList<>()).add(a.getNota());
				}
			}
		}

		List<Filme> recomendados = new ArrayList<>();
		Map<Integer, Double> medias = new HashMap<>();

		for (Map.Entry<Integer, List<Integer>> e : notasCandidatos.entrySet()) {
			Filme f = mapaFilmes.get(e.getKey());
			if (f == null || diretoresOdiados.contains(f.getDiretor()))
				continue; // Anti-Hater [cite: 82]

			double s = 0;
			for (int n : e.getValue())
				s += n;
			medias.put(f.getId(), s / e.getValue().size());
			recomendados.add(f);
		}

		Comparator<Filme> comparadorMulticriterio = Comparator.comparingDouble((Filme f) -> medias.get(f.getId()))
				.reversed() 
				.thenComparing(Comparator.comparingInt(Filme::getAno).reversed()) 
				.thenComparing(Filme::getTitulo); 
		recomendados.sort(comparadorMulticriterio);

		return recomendados;
	}
}