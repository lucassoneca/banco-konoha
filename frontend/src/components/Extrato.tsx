import { formatarData, formatarMoeda } from '../services/formato';
import type { Movimentacao } from '../types';

export default function Extrato({ movimentacoes }: { movimentacoes: Movimentacao[] }) {
  if (movimentacoes.length === 0) {
    return <p className="extrato-vazio">Nenhum lançamento ainda. Faça um depósito para começar.</p>;
  }
  return (
    <table className="extrato">
      <caption className="so-leitor">Extrato, do lançamento mais novo para o mais antigo</caption>
      <thead>
        <tr><th scope="col">Data</th><th scope="col">Lançamento</th><th scope="col">Valor</th><th scope="col">Saldo</th></tr>
      </thead>
      <tbody>
        {movimentacoes.map((m) => (
          <tr key={m.id}>
            <td>{formatarData(m.dataHora)}</td>
            <td>{m.descricao}</td>
            <td className={m.valor < 0 ? 'saida' : 'entrada'}>{m.valor > 0 && '+'}{formatarMoeda(m.valor)}</td>
            <td>{formatarMoeda(m.saldoDepois)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
