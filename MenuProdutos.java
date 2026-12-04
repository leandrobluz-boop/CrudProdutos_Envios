import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class MenuProdutos {
    // Ferramenta para ler o que o usuário digita no teclado
    private static final Scanner teclado = new Scanner(System.in);
    // Objeto responsável por acessar e manipular os dados no banco
    private static final ProdutoDAO dao = new ProdutoDAO();

    public static void main(String[] args) {
        int opcao;
        // Loop que mantém o menu rodando até o usuário digitar 0 (Sair)
        do {
            System.out.println();
            System.out.println("=== PRODUTOS == EMPRESA A ===");
            System.out.println("1-Cadastrar  2-Listar  3-Alterar  4-Excluir");
            System.out.println("5-Buscar código  6-Estoque baixo  7-Valor estoque  8-Pesquisar descrição  0-Sair");
            opcao = lerInteiro("Opção: ");

            try {
                // Executa a ação correspondente à opção escolhida
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> alterar();
                    case 4 -> excluir();
                    case 5 -> buscarCodigo();
                    case 6 -> estoqueBaixo();
                    case 7 -> valorEstoque();
                    case 8 -> pesquisarDescricao();
                    case 0 -> System.out.println("Fim do programa.");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (SQLException e) {
                // Captura e exibe erros de conexão ou consulta no banco de dados
                System.out.println("Erro no banco de dados: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    // Pede os dados, valida e salva um novo produto no banco
    private static void cadastrar() throws SQLException {
        String codigo = lerTexto("Código: ");
        String descricao = lerTexto("Descrição: ");
        double preco = lerDecimal("Preço (R$): ");
        int estoque = lerInteiro("Estoque: ");
        if (!validar(codigo, descricao, preco, estoque)) return;

        dao.inserir(new Produto(0, codigo, descricao, preco, estoque));
        System.out.println("Produto cadastrado!");
    }

    // Busca todos os produtos no banco e exibe em formato de tabela
    private static void listar() throws SQLException {
        List<Produto> produtos = dao.listar();
        System.out.printf("%-4s %-9s %-28s %10s %8s%n",
                "ID", "Código", "Descrição", "Preço", "Estoque");
        for (Produto p : produtos) {
            System.out.printf("%-4d %-9s %-28s %10.2f %8d%n",
                    p.getId(), p.getCodigo(), p.getDescricao(), p.getPreco(), p.getEstoque());
        }
        System.out.println(produtos.size() + " produto(s).");
    }

    // Atualiza descrição, preço e estoque de um produto existente pelo ID
    private static void alterar() throws SQLException {
        int id = lerInteiro("ID do produto: ");
        String descricao = lerTexto("Nova descrição: ");
        double preco = lerDecimal("Novo preço (R$): ");
        int estoque = lerInteiro("Novo estoque: ");
        if (descricao.isBlank() || preco < 0 || estoque < 0) {
            System.out.println("Descrição obrigatória; preço e estoque não podem ser negativos.");
            return;
        }

        Produto p = new Produto(id, "", descricao, preco, estoque);
        if (dao.atualizar(p) > 0) System.out.println("Produto alterado!");
        else System.out.println("Nenhum produto com o ID " + id + ".");
    }

    // Remove um produto pelo ID após pedir confirmação ao usuário
    private static void excluir() throws SQLException {
        int id = lerInteiro("ID do produto: ");
        String resposta = lerTexto("Confirma a exclusão (S/N)? ");
        if (resposta.equalsIgnoreCase("S")) {
            if (dao.excluir(id) > 0) System.out.println("Produto excluído!");
            else System.out.println("Nenhum produto com o ID " + id + ".");
        }
    }

    // Verifica se os dados digitados respeitam o tamanho e os valores permitidos
    private static boolean validar(String codigo, String descricao, double preco, int estoque) {
        if (codigo.isBlank() || codigo.length() > 10 || descricao.isBlank()
                || descricao.length() > 100 || preco < 0 || estoque < 0) {
            System.out.println("Confira os campos: código (até 10), descrição (até 100), preço e estoque não negativos.");
            return false;
        }
        return true;
    }

    // Mostra uma pergunta e lê o texto digitado, removendo espaços extras nas pontas
    private static String lerTexto(String pergunta) {
        System.out.print(pergunta);
        return teclado.nextLine().trim();
    }

    // Garante que o usuário digite um número inteiro válido (repete se digitar letras)
    private static int lerInteiro(String pergunta) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(pergunta));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    // Garante que o usuário digite um número decimal válido e não negativo (aceita vírgula ou ponto)
    private static double lerDecimal(String pergunta) {
        while (true) {
            try {
                double valor = Double.parseDouble(lerTexto(pergunta).replace(",", "."));
                if (valor < 0) {
                    System.out.println("Digite um valor igual ou maior que zero.");
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Digite um número, por exemplo 37,50.");
            }
        }
    }

    // Procura um produto específico pelo seu código
    private static void buscarCodigo() throws SQLException {
        String codigo = lerTexto("Código do produto: ");
        Produto p = dao.buscarPorCodigo(codigo);
        if (p == null) {
            System.out.println("Produto não encontrado.");
        } else {
            System.out.printf("%s - %s | R$ %.2f | Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getPreco(), p.getEstoque());
        }
    }

    // Lista apenas os produtos com quantidade abaixo do limite informado
    private static void estoqueBaixo() throws SQLException {
        int limite = lerInteiro("Limite de estoque: ");
        List<Produto> produtos = dao.listarEstoqueBaixo(limite);
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto abaixo do limite.");
            return;
        }
        for (Produto p : produtos) {
            System.out.printf("%s - %s | Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getEstoque());
        }
    }

    // Calcula e exibe o valor financeiro total de todos os produtos em estoque
    private static void valorEstoque() throws SQLException {
        System.out.printf("Valor total do estoque: R$ %.2f%n", dao.valorTotalEstoque());
    }

    // Busca produtos que contenham uma palavra ou trecho na descrição
    private static void pesquisarDescricao() throws SQLException {
        String trecho = lerTexto("Trecho da descrição: ");
        List<Produto> produtos = dao.buscarPorDescricao(trecho);
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto encontrado.");
            return;
        }
        for (Produto p : produtos) {
            System.out.printf("%s - %s | R$ %.2f | Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getPreco(), p.getEstoque());
        }
    }
}
