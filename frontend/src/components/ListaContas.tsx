import { formatarMoeda, NOME_TIPO } from '../services/formato';
import type { Conta } from '../types';

interface ListaContasProps {
  contas: Conta[];
  selecionada: number | null;
  onSelecionar: (id: number) => void;
}

export default function ListaContas({ contas, selecionada, onSelecionar }: ListaContasProps) {
  return (
    <ul className="lista-contas">
      {contas.map((conta) => (
        <li key={conta.id}>
          <button aria-pressed={conta.id === selecionada} onClick={() => onSelecionar(conta.id)}>
            <strong>{conta.titular}</strong>
            <span className="numero">{formatarMoeda(conta.saldo)}</span>
            <small>{NOME_TIPO[conta.tipo]} {conta.id}</small>
          </button>
        </li>
      ))}
    </ul>
  );
}
