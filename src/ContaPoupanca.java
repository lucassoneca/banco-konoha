import java.util.Scanner;

public class ContaPoupanca extends ContaBancaria{
    Scanner scanner = new Scanner(System.in);

    public ContaPoupanca(double saldo) {
        super(saldo);
    }

    @Override
    public void consultarSaldo() {
        System.out.println("O saldo de sua poupança é de R$ " + saldo);
    }

    @Override
    public void depositar(double valor) {
        System.out.println("Quando deseja depositar em sua conta corrente?");
        valor = scanner.nextDouble();
        System.out.println("Seu depósito de R$ " + valor + " foi realizado com sucesso!, foi descontado 1% de imposto do seu depósito");
        double desconto = valor * 0.01;
        saldo = valor - desconto;
    }
}
