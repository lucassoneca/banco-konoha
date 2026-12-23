import { useCallback, useEffect, useState } from 'react';
import Aviso from '../components/Aviso';
import Extrato from '../components/Extrato';
import FormOperacao from '../components/FormOperacao';
import ListaContas from '../components/ListaContas';
import NovaConta from '../components/NovaConta';
import { mensagemDoErro } from '../services/api';
import { buscarExtrato, listarContas } from '../services/contaService';
import { formatarMoeda, NOME_TIPO } from '../services/formato';
import type { Conta, Movimentacao } from '../types';

export default function Caixa() {
  const [contas, setContas] = useState<Conta[]>([]);
  const [selecionada, setSelecionada] = useState<number | null>(null);
  const [extrato, setExtrato] = useState<Movimentacao[]>([]);
  const [erro, setErro] = useState('');

  /** Busca as contas e o extrato da conta aberta. */
  const carregar = useCallback(async (id: number | null) => {
    try {
      const lista = await listarContas();
      const aberta = id ?? lista[0]?.id ?? null;
      setExtrato(aberta ? await buscarExtrato(aberta) : []);
      setContas(lista);
      setSelecionada(aberta);
      setErro('');
    } catch (e) {
      setErro(mensagemDoErro(e));
    }
  }, []);

  useEffect(() => {
    carregar(null);
  }, [carregar]);

  const conta = contas.find((c) => c.id === selecionada);

  return (
    <div className="caixa">
      <aside>
        <div className="titulo-contas">
          <h2>Contas</h2>
          <NovaConta contas={contas} onCriar={(nova) => carregar(nova.id)} />
        </div>
        <ListaContas contas={contas} selecionada={selecionada} onSelecionar={carregar} />
      </aside>

      {erro && <Aviso tipo="erro">{erro}</Aviso>}
      {!conta && !erro && <Aviso>Carregando as contas…</Aviso>}
      {conta && (
        <section className="caderneta" aria-label={`Caderneta de ${conta.titular}`}>
          <div className="folha folha-conta">
            <h1>{conta.titular}</h1>
            <p>{NOME_TIPO[conta.tipo]} <span className="numero">{conta.id}</span></p>
            <p className={conta.saldo < 0 ? 'saldo negativo numero' : 'saldo numero'}>{formatarMoeda(conta.saldo)}</p>
            <p className="limite">
              {conta.limite > 0
                ? <>Pode usar até <span className="numero">{formatarMoeda(conta.saldo + conta.limite)}</span>, com o limite</>
                : 'Esta conta não fica negativa'}
            </p>
            <FormOperacao key={conta.id} conta={conta} contas={contas} onConcluir={() => carregar(conta.id)} />
          </div>
          <div className="folha folha-extrato">
            <h2>Extrato</h2>
            <Extrato movimentacoes={extrato} />
          </div>
        </section>
      )}
    </div>
  );
}
