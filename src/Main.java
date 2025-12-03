public class Main {
    public static void main(String[] args) {

        ContaCorrente contaCorrente = new ContaCorrente(0);
        contaCorrente.depositar(100);
        contaCorrente.consultarSaldo();

        ContaPoupanca contaPoupanca = new ContaPoupanca(0);
        contaPoupanca.depositar(100);
        contaPoupanca.consultarSaldo();
    }
}
