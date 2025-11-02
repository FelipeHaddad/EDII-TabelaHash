package TabelaHashDispersaoDupla;

public class TabelaHashDispersaoDupla {

    private static class No {
        int chave;
        String valor;

        No(int chave, String valor) {
            this.chave = chave;
            this.valor = valor;
        }
    }

    private No[] tabela;
    private final int m;
    private int n;
    private final No SENTINELA_REMOVIDO;

    public TabelaHashDispersaoDupla(int tamanho) {
        if (tamanho <= 1) {
            throw new IllegalArgumentException("Tamanho da tabela deve ser maior que 1");
        }
        this.m = tamanho;
        this.tabela = new No[m];
        this.n = 0;
        this.SENTINELA_REMOVIDO = new No(-1, "");
    }

    private int funcaoHash1(int chave) {
        return Math.abs(chave % m);
    }

    private int funcaoHash2(int chave) {
        return 1 + (Math.abs(chave % (m - 1)));
    }

    public void inserir(int chave, String valor) {
        if (n >= m) {
            throw new RuntimeException("Erro: Tabela hash esta cheia!");
        }

        int h1 = funcaoHash1(chave);
        int h2 = funcaoHash2(chave);
        int indice;
        int indiceRemovido = -1;

        for (int k = 0; k < m; k++) {
            indice = (h1 + k * h2) % m;
            No no = tabela[indice];

            if (no == null) {
                int indiceInsercao = (indiceRemovido != -1) ? indiceRemovido : indice;
                tabela[indiceInsercao] = new No(chave, valor);
                n++;
                return;
            }

            if (no == SENTINELA_REMOVIDO) {
                if (indiceRemovido == -1) {
                    indiceRemovido = indice;
                }
            } else if (no.chave == chave) {
                no.valor = valor;
                return;
            }
        }

        if (indiceRemovido != -1) {
            tabela[indiceRemovido] = new No(chave, valor);
            n++;
            return;
        }
    }

    public String buscar(int chave) {
        int h1 = funcaoHash1(chave);
        int h2 = funcaoHash2(chave);
        int indice;

        for (int k = 0; k < m; k++) {
            indice = (h1 + k * h2) % m;
            No no = tabela[indice];

            if (no == null) {
                return null;
            }

            if (no != SENTINELA_REMOVIDO && no.chave == chave) {
                return no.valor;
            }
        }
        return null;
    }

    public boolean remover(int chave) {
        int h1 = funcaoHash1(chave);
        int h2 = funcaoHash2(chave);
        int indice;

        for (int k = 0; k < m; k++) {
            indice = (h1 + k * h2) % m;
            No no = tabela[indice];

            if (no == null) {
                return false;
            }

            if (no != SENTINELA_REMOVIDO && no.chave == chave) {
                tabela[indice] = SENTINELA_REMOVIDO;
                n--;
                return true;
            }
        }
        return false;
    }

    public void imprimirTabela() {
        System.out.println("--- Estado da Tabela Hash ---");
        System.out.println("Tamanho (m): " + m);
        System.out.println("Ocupacao (n): " + n);
        System.out.println("---------------------------------");
        System.out.println("Idx | Chave | Valor");
        System.out.println("---------------------------------");
        for (int i = 0; i < m; i++) {
            No n = tabela[i];
            if (n == null) {
                System.out.printf("[%d] | -     | -\n", i);
            } else if (n == SENTINELA_REMOVIDO) {
                System.out.printf("[%d] | <DEL> | -\n", i);
            } else {
                System.out.printf("[%d] | %-5d | %s\n", i, n.chave, n.valor);
            }
        }
        System.out.println("---------------------------------");
    }

    public static void main(String[] args) {
        TabelaHashDispersaoDupla tabela = new TabelaHashDispersaoDupla(7);

        System.out.println(">> Tabela Inicial:");
        tabela.imprimirTabela();

        System.out.println("\n>> Inserindo chaves: 74, 92, 32, 70, 47");
        tabela.inserir(74, "Item 74");
        tabela.inserir(92, "Item 92");
        tabela.inserir(32, "Item 32");
        tabela.inserir(70, "Item 70");
        tabela.inserir(47, "Item 47");

        System.out.println("\n>> Tabela apos insercoes:");
        tabela.imprimirTabela();

        System.out.println("\n>> Buscando chaves:");
        System.out.println("Buscar(70): " + tabela.buscar(70));
        System.out.println("Buscar(32): " + tabela.buscar(32));
        System.out.println("Buscar(99): " + tabela.buscar(99));

        System.out.println("\n>> Removendo chave 92:");
        boolean removeu = tabela.remover(92);
        System.out.println("Removeu 92? " + removeu);
        System.out.println("Buscar(92) apos remocao: " + tabela.buscar(92));

        System.out.println("\n>> Tabela apos remocao:");
        tabela.imprimirTabela();

        System.out.println("\n>> Inserindo chave 16 (deve ocupar o slot <DEL>):");
        tabela.inserir(16, "Item 16");

        System.out.println("\n>> Tabela apos nova insercao:");
        tabela.imprimirTabela();
    }
}