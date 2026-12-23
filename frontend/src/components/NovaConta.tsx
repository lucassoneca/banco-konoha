import { useRef, useState } from 'react';
import Aviso from './Aviso';
import { mensagemDoErro } from '../services/api';
import { abrirConta, cadastrarCliente } from '../services/contaService';
import type { Conta, TipoConta } from '../types';

interface NovaContaProps {
  contas: Conta[];
  onCriar: (conta: Conta) => void;
}

const NOVO = 'novo';

/** Abre uma conta para um cliente novo ou para um que já existe. */
export default function NovaConta({ contas, onCriar }: NovaContaProps) {
  const janela = useRef<HTMLDialogElement>(null);
  const [cliente, setCliente] = useState(NOVO);
  const [nome, setNome] = useState('');
  const [tipo, setTipo] = useState<TipoConta>('CORRENTE');
  const [erro, setErro] = useState('');

  const clientes = [...new Map(contas.map((c) => [c.clienteId, c.titular]))];

  const abrir = () => {
    setErro('');
    janela.current?.showModal();
  };

  const enviar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErro('');
    try {
      const conta = cliente === NOVO ? await cadastrarCliente(nome, tipo) : await abrirConta(Number(cliente), tipo);
      janela.current?.close();
      setNome('');
      setCliente(NOVO);
      onCriar(conta);
    } catch (falha) {
      setErro(mensagemDoErro(falha));
    }
  };

  return (
    <>
      <button className="botao" onClick={abrir}>Abrir conta</button>
      <dialog ref={janela} aria-labelledby="titulo-nova-conta">
        <form onSubmit={enviar}>
          <h2 id="titulo-nova-conta">Abrir conta</h2>
          <div className="campo">
            <label htmlFor="cliente">Cliente</label>
            <select id="cliente" value={cliente} onChange={(e) => setCliente(e.target.value)}>
              <option value={NOVO}>Cliente novo</option>
              {clientes.map(([id, titular]) => <option key={id} value={id}>{titular}</option>)}
            </select>
          </div>
          {cliente === NOVO && (
            <div className="campo">
              <label htmlFor="nome">Nome</label>
              <input id="nome" required maxLength={80} autoComplete="off" value={nome} onChange={(e) => setNome(e.target.value)} />
              <small>Use um nome fictício. Todos que abrem esta página veem as contas.</small>
            </div>
          )}
          <div className="campo">
            <label htmlFor="tipo">Tipo</label>
            <select id="tipo" value={tipo} onChange={(e) => setTipo(e.target.value as TipoConta)}>
              <option value="CORRENTE">Conta corrente, com limite de R$ 500</option>
              <option value="POUPANCA">Poupança, com 1% de imposto no depósito</option>
            </select>
          </div>
          {erro && <Aviso tipo="erro">{erro}</Aviso>}
          <div className="acoes">
            <button type="button" className="botao" onClick={() => janela.current?.close()}>Cancelar</button>
            <button className="botao botao-principal">Abrir conta</button>
          </div>
        </form>
      </dialog>
    </>
  );
}
