export type TipoConta = 'CORRENTE' | 'POUPANCA';
export type Operacao = 'depositos' | 'saques' | 'transferencias';

export interface Conta {
  id: number;
  tipo: TipoConta;
  clienteId: number;
  titular: string;
  saldo: number;
  limite: number;
}

export interface Movimentacao {
  id: number;
  tipo: string;
  descricao: string;
  valor: number;
  saldoDepois: number;
  dataHora: string;
}
