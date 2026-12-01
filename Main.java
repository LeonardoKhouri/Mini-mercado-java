import java.util.Scanner;
import java.io.File;
import java.io.PrintWriter;
import java.io.IOException;

public class Main {
    static Scanner teclado = new Scanner(System.in);
    static Produto[] produtos = new Produto[100];
    static Cliente[] clientes = new Cliente[100];
    static int np = 0, nc = 0;

    public static void main(String[] args) {
        carregar();
        int opcao;
        do {
            System.out.println("\n1. Produtos\n2. Clientes\n3. Realizar Compra\n4. Controle de Estoque\n0. Sair");
            opcao = numero("Opcao: ", 0);
            switch (opcao) {
                case 1: menuProdutos(); break;
                case 2: menuClientes(); break;
                case 3: compra(); break;
                case 4: estoque(); break;
                case 0: break;
                default: System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    static String texto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String valor = teclado.nextLine().trim();
            if (!valor.isEmpty() && !valor.contains(";")) return valor;
            System.out.println("Campo invalido.");
        }
    }

    static int numero(String mensagem, int minimo) {
        while (true) {
            try {
                int n = Integer.parseInt(texto(mensagem));
                if (n >= minimo) return n;
            } catch (NumberFormatException e) {
            }
            System.out.println("Numero invalido.");
        }
    }

    static double preco() {
        while (true) {
            try {
                double p = Double.parseDouble(texto("Preco: ").replace(',', '.'));
                if (p > 0 && Double.isFinite(p)) return p;
            } catch (NumberFormatException e) {
            }
            System.out.println("Preco invalido.");
        }
    }

    static int buscarProduto(int codigo) {
        for (int i = 0; i < np; i++)
            if (produtos[i].codigo == codigo) return i;
        return -1;
    }

    static int buscarCliente(String cpf) {
        for (int i = 0; i < nc; i++)
            if (clientes[i].cpf.equals(cpf)) return i;
        return -1;
    }

    static void mostrar(Produto p) {
        System.out.printf("%d - %s | R$ %.2f | Estoque: %d%n", p.codigo, p.nome, p.preco, p.estoque);
    }

    static void mostrar(Cliente c) {
        System.out.println(c.cpf + " - " + c.nome + " - " + c.telefone + " - " + c.email);
    }

    static int menu(String tipo) {
        System.out.println("\n1. Cadastrar " + tipo + "\n2. Listar " + tipo + "s\n3. Buscar " + tipo + "\n4. Alterar " + tipo + "\n5. Remover " + tipo + "\n0. Voltar");
        return numero("Opcao: ", 0);
    }

    static void menuProdutos() {
        int op;
        do {
            op = menu("Produto");
            if (op == 2) {
                for (int i = 0; i < np; i++) mostrar(produtos[i]);
            } else if (op == 1) {
                if (np == produtos.length) {
                    System.out.println("Limite atingido.");
                    continue;
                }
                int codigo = numero("Codigo: ", 1);
                if (buscarProduto(codigo) != -1) {
                    System.out.println("Codigo ja existe.");
                    continue;
                }
                produtos[np++] = novoProduto(codigo);
                salvarProdutos();
            } else if (op >= 3 && op <= 5) {
                int i = buscarProduto(numero("Codigo: ", 1));
                if (i == -1) System.out.println("Produto nao encontrado.");
                else if (op == 3) mostrar(produtos[i]);
                else {
                    if (op == 4) produtos[i] = novoProduto(produtos[i].codigo);
                    else {
                        for (int j = i; j < np - 1; j++) produtos[j] = produtos[j + 1];
                        produtos[--np] = null;
                    }
                    salvarProdutos();
                }
            } else if (op != 0) System.out.println("Opcao invalida.");
        } while (op != 0);
    }

    static Produto novoProduto(int codigo) {
        return new Produto(codigo, texto("Nome: "), preco(), numero("Estoque: ", 0));
    }

    static void menuClientes() {
        int op;
        do {
            op = menu("Cliente");
            if (op == 2) {
                for (int i = 0; i < nc; i++) mostrar(clientes[i]);
            } else if (op == 1) {
                if (nc == clientes.length) {
                    System.out.println("Limite atingido.");
                    continue;
                }
                String documento = texto("CPF: ");
                if (buscarCliente(documento) != -1) {
                    System.out.println("CPF ja existe.");
                    continue;
                }
                clientes[nc++] = novoCliente(documento);
                salvarClientes();
            } else if (op >= 3 && op <= 5) {
                int i = buscarCliente(texto("CPF: "));
                if (i == -1) System.out.println("Cliente nao encontrado.");
                else if (op == 3) mostrar(clientes[i]);
                else {
                    if (op == 4) clientes[i] = novoCliente(clientes[i].cpf);
                    else {
                        for (int j = i; j < nc - 1; j++) clientes[j] = clientes[j + 1];
                        clientes[--nc] = null;
                    }
                    salvarClientes();
                }
            } else if (op != 0) System.out.println("Opcao invalida.");
        } while (op != 0);
    }

    static Cliente novoCliente(String cpf) {
        return new Cliente(cpf, texto("Nome: "), texto("Telefone: "), texto("Email: "));
    }

    static void compra() {
        String resposta = texto("Sou cadastrado? (S/N): ");
        if (resposta.equalsIgnoreCase("S")) {
            int i = buscarCliente(texto("CPF: "));
            if (i == -1) {
                System.out.println("Cliente nao encontrado.");
                return;
            }
            System.out.println("Cliente: " + clientes[i].nome);
        } else if (!resposta.equalsIgnoreCase("N")) {
            System.out.println("Resposta invalida.");
            return;
        }
        int[] itens = new int[100];
        for (int i = 0; i < np; i++) mostrar(produtos[i]);
        int codigo;
        while ((codigo = numero("Codigo (0 para finalizar): ", 0)) != 0) {
            int i = buscarProduto(codigo);
            if (i == -1) {
                System.out.println("Produto nao encontrado.");
                continue;
            }
            int qtd = numero("Quantidade: ", 1);
            if (qtd > produtos[i].estoque - itens[i]) System.out.println("Estoque insuficiente.");
            else itens[i] += qtd;
        }
        double total = 0;
        System.out.println("\nResumo da compra:");
        for (int i = 0; i < np; i++) {
            if (itens[i] > 0) {
                Produto p = produtos[i];
                double subtotal = p.preco * itens[i];
                System.out.printf("%s | Qtd: %d | Unitario: R$ %.2f | Subtotal: R$ %.2f%n", p.nome, itens[i], p.preco, subtotal);
                p.estoque -= itens[i];
                total += subtotal;
            }
        }
        System.out.printf("Total: R$ %.2f%n", total);
        salvarProdutos();
    }

    static void estoque() {
        int op;
        do {
            System.out.println("\n1. Consultar estoque\n0. Voltar");
            op = numero("Opcao: ", 0);
            if (op == 1) {
                for (int i = 0; i < np; i++) {
                    System.out.println(produtos[i].codigo + " - " + produtos[i].nome + " | Estoque: " + produtos[i].estoque);
                }
            } else if (op != 0) System.out.println("Opcao invalida.");
        } while (op != 0);
    }

    static void salvarProdutos() {
        try (PrintWriter arq = new PrintWriter("produtos.csv", "UTF-8")) {
            arq.println("codigo;nome;preco;estoque");
            for (int i = 0; i < np; i++) {
                Produto p = produtos[i];
                arq.println(p.codigo + ";" + p.nome + ";" + p.preco + ";" + p.estoque);
            }
            if (arq.checkError()) System.out.println("Erro ao salvar produtos.");
        } catch (IOException e) {
            System.out.println("Erro ao salvar produtos.");
        }
    }

    static void salvarClientes() {
        try (PrintWriter arq = new PrintWriter("clientes.csv", "UTF-8")) {
            arq.println("cpf;nome;telefone;email");
            for (int i = 0; i < nc; i++) {
                Cliente c = clientes[i];
                arq.println(c.cpf + ";" + c.nome + ";" + c.telefone + ";" + c.email);
            }
            if (arq.checkError()) System.out.println("Erro ao salvar clientes.");
        } catch (IOException e) {
            System.out.println("Erro ao salvar clientes.");
        }
    }

    static void carregar() {
        try (Scanner arq = new Scanner(new File("produtos.csv"), "UTF-8")) {
            if (arq.hasNextLine()) arq.nextLine();
            while (arq.hasNextLine() && np < produtos.length) {
                String[] d = arq.nextLine().split(";", -1);
                if (d.length == 4) {
                    try {
                        produtos[np] = new Produto(Integer.parseInt(d[0]), d[1], Double.parseDouble(d[2]), Integer.parseInt(d[3]));
                        np++;
                    } catch (NumberFormatException e) {
                        System.out.println("Produto invalido no CSV.");
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Arquivo de produtos indisponivel.");
        }
        try (Scanner arq = new Scanner(new File("clientes.csv"), "UTF-8")) {
            if (arq.hasNextLine()) arq.nextLine();
            while (arq.hasNextLine() && nc < clientes.length) {
                String[] d = arq.nextLine().split(";", -1);
                if (d.length == 4) clientes[nc++] = new Cliente(d[0], d[1], d[2], d[3]);
            }
        } catch (IOException e) {
            System.out.println("Arquivo de clientes indisponivel.");
        }
    }
}
