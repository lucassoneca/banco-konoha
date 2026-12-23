import { useState } from 'react';
import Aviso from './Aviso';
import { mensagemDoErro } from '../services/api';
import { operar } from '../services/contaService';
import { formatarMoeda, lerValor, NOME_TIPO } from '../services/formato';
import type { Conta, Operacao } from '../types';

const OPERACOES: Record<Operacao, { nome: string; feito: string }> = {
  depositos: { nome: 'Depositar', feito: 'Depósito feito' },
  saques: { nome: 'Sacar', feito: 'Saque feito' },
  transferencias: { nome: 'Transferir', feito: 'Transferência feita' },
};

interface FormOperacaoProps {
  conta: Conta;
  contas: Conta[];
  onConcluir: () => Promise<void>;
}

export default function FormOperacao({ conta, contas, onConcluir }: FormOperacaoProps) {
  const [operacao, setOperacao] = useState<Operacao>('depositos');
  const [texto, setTexto] = useState('');
  const [destino, setDestino] = useState('');
  const [retorno, setRetorno] = useState<{ tipo: 'erro' | 'sucesso'; texto: string } | null>(null);
  const [enviando, setEnviando] = useState(false);

  const outras = contas.filter((c) => c.id !== conta.id);
  const { nome, feito } = OPERACOES[operacao];

  const escolher = (nova: Operacao) => {
    setOperacao(nova);
    setRetorno(null);
  };

  const enviar = async (e: React.FormEvent) => {
    e.preventDefault();
    const valor = lerValor(texto);
    if (valor === null) return setRetorno({ tipo: 'erro', texto: 'Digite um valor como 150 ou 150,50.' });

    setEnviando(true);
    setRetorno(null);
    try {
      await operar(conta.id, operacao, valor, operacao === 'transferencias' ? Number(destino) : undefined);
      await onConcluir();
      setTexto('');
      setRetorno({ tipo: 'sucesso', texto: `${feito}: ${formatarMoeda(valor)}.` });
    } catch (falha) {
      setRetorno({ tipo: 'erro', texto: mensagemDoErro(falha) });
    } finally {
      setEnviando(false);
    }
  };

  return (
    <form className="operacao" onSubmit={enviar}>
      <fieldset className="escolha">
        <legend className="so-leitor">Operação</legend>
        {(Object.keys(OPERACOES) as Operacao[]).map((chave) => (
          <label key={chave}>
            <input type="radio" name="operacao" checked={operacao === chave} onChange={() => escolher(chave)} />
            <span>{OPERACOES[chave].nome}</span>
          </label>
        ))}
      </fieldset>

      {operacao === 'transferencias' && (
        <div className="campo">
          <label htmlFor="destino">Para qual conta</label>
          <select id="destino" required value={destino} onChange={(e) => setDestino(e.target.value)}>
            <option value="">Escolha</option>
            {outras.map((c) => <option key={c.id} value={c.id}>{c.titular}, {NOME_TIPO[c.tipo].toLowerCase()} {c.id}</option>)}
          </select>
        </div>
      )}

      <div className="campo">
        <label htmlFor="valor">Valor em reais</label>
        <input id="valor" required inputMode="decimal" autoComplete="off" placeholder="0,00" value={texto} onChange={(e) => setTexto(e.target.value)} />
        {operacao === 'depositos' && conta.tipo === 'POUPANCA' && <small>A poupança desconta 1% de imposto.</small>}
      </div>

      <button className="botao botao-principal" disabled={enviando}>{nome}</button>
      {retorno && <Aviso tipo={retorno.tipo}>{retorno.texto}</Aviso>}
    </form>
  );
}
