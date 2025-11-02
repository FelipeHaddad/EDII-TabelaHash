package TabelaHashEncadeamentoInterno;

public class TabelaHashEncadeamentoInterno {

    private static class No {
        int chave;
        String valor;
        boolean ocupado;
        int proximo;

        No() {
            this.chave = 0;
            this.valor = null;
            this.ocupado = false;
            this.proximo = -1;
        }
    }

    private No[] tabela;
    private final int m;
    private final int p;
    private final int s;
    private int inicioListaLivre;

    public TabelaHashEncadeamentoInterno(int p, int s) {
        if (p <= 0 || s <= 0) {
            throw new IllegalArgumentException("p e s devem ser maiores que 0");
        }
        this.p = p;
        this.s = s;
        this.m = p + s;
        this.tabela = new No[m];

        for (int i = 0; i < p; i++) {
            tabela[i] = new No();
        }

        this.inicioListaLivre = p;
        for (int i = p; i < m - 1; i++) {
            tabela[i] = new No();
            tabela[i].proximo = i + 1;
        }
        tabela[m - 1] = new No();
        tabela[m - 1].proximo = -1;
    }

    private int funcaoHash(int chave) {
        return Math.abs(chave % p);
    }

    private int obterSlotLivre() {
        if (inicioListaLivre == -1) {
            throw new RuntimeException("Erro: Área de colisão está cheia!");
        }
        int indiceLivre = inicioListaLivre;
        inicioListaLivre = tabela[indiceLivre].proximo;
        return indiceLivre;
    }

    private void liberarSlot(int indice) {
        if (indice < p) {
            System.err.println("Aviso: Tentando liberar slot da área primária.");
            return;
        }
        tabela[indice].ocupado = false;
        tabela[indice].valor = null;
        tabela[indice].proximo = inicioListaLivre;
        inicioListaLivre = indice;
    }

    public void inserir(int chave, String valor) {
        int indice = funcaoHash(chave);
        No noBase = tabela[indice];

        if (!noBase.ocupado) {
            noBase.chave = chave;
            noBase.valor = valor;
            noBase.ocupado = true;
            noBase.proximo = -1;
            return;
        }

        int atual = indice;
        while (tabela[atual].proximo != -1) {
            if (tabela[atual].chave == chave) {
                tabela[atual].valor = valor;
                return;
            }
            atual = tabela[atual].proximo;
        }

        if (tabela[atual].chave == chave) {
            tabela[atual].valor = valor;
            return;
        }

        int indiceNovoSlot = obterSlotLivre();
        tabela[atual].proximo = indiceNovoSlot;

        tabela[indiceNovoSlot].chave = chave;
        tabela[indiceNovoSlot].valor = valor;
        tabela[indiceNovoSlot].ocupado = true;
        tabela[indiceNovoSlot].proximo = -1;
    }

    public String buscar(int chave) {
        int indice = funcaoHash(chave);
        int atual = indice;

        while (atual != -1) {
            No no = tabela[atual];
            if (no.ocupado && no.chave == chave) {
                return no.valor;
            }
            atual = no.proximo;
        }
        return null;
    }

    public boolean remover(int chave) {
        int indice = funcaoHash(chave);
        int atual = indice;
        int anterior = -1;

        while (atual != -1) {
            No no = tabela[atual];
            if (no.ocupado && no.chave == chave) {
                break;
            }
            anterior = atual;
            atual = no.proximo;
        }

        if (atual == -1) {
            return false;
        }

        No noParaRemover = tabela[atual];

        if (anterior == -1) {
            if (noParaRemover.proximo == -1) {
                noParaRemover.ocupado = false;
            } else {
                int indiceNoColisao = noParaRemover.proximo;
                No noColisao = tabela[indiceNoColisao];

                noParaRemover.chave = noColisao.chave;
                noParaRemover.valor = noColisao.valor;
                noParaRemover.proximo = noColisao.proximo;

                liberarSlot(indiceNoColisao);
            }
        } else {
            tabela[anterior].proximo = noParaRemover.proximo;
            liberarSlot(atual);
        }

        return true;
    }

    public void imprimirTabela() {
        System.out.println("--- Estado da Tabela Hash ---");
        System.out.println("Tamanho (m): " + m + " (p=" + p + ", s=" + s + ")");
        System.out.println("---------------------------------");
        System.out.println("Idx | Ocupado | Chave | Valor      | Próx. (Índice)");
        System.out.println("---------------------------------");
        for (int i = 0; i < m; i++) {
            No n = tabela[i];
            String area = (i < p) ? "P" : "C";
            System.out.printf("[%d %s]| %-7s | %-5s | %-10s | %d\n",
                    i, area, n.ocupado,
                    n.ocupado ? n.chave : "-",
                    n.ocupado ? n.valor : "-",
                    n.proximo);
        }
        System.out.println("---------------------------------");
        System.out.println("Cabeça da Lista Livre: " + inicioListaLivre);
        System.out.println("---------------------------------");
    }

    public static void main(String[] args) {
        int p = 4;
        int s = 3;
        TabelaHashEncadeamentoInterno tabelaHash = new TabelaHashEncadeamentoInterno(p, s);

        System.out.println(">> Tabela Inicial:");
        tabelaHash.imprimirTabela();

        System.out.println("\n>> Inserindo chaves: 48, 3, 80, 31, 20");
        tabelaHash.inserir(48, "Item 48");
        tabelaHash.inserir(3, "Item 3");
        tabelaHash.inserir(80, "Item 80");
        tabelaHash.inserir(31, "Item 31");
        tabelaHash.inserir(20, "Item 20");

        System.out.println("\n>> Tabela após inserções:");
        tabelaHash.imprimirTabela();
    }
}