public class ContaCorrente extends ContaBancaria{

    public ContaCorrente(double saldo) {
        super(saldo);
    }

    @Override
    public void consultarSaldo() {
        System.out.println("Seu saldo é de: " + saldo);
    }

    @Override
    public void depositar(double valor) {
        System.out.println("Seu depósito de R$ " + valor + " foi realizado com sucesso!" );
        saldo = saldo + valor;
    }
}
