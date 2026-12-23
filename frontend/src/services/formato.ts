import type { TipoConta } from '../types';

export const NOME_TIPO: Record<TipoConta, string> = { CORRENTE: 'Conta corrente', POUPANCA: 'Poupança' };

const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
const data = new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' });

export const formatarMoeda = (valor: number) => moeda.format(valor);
export const formatarData = (valor: string) => data.format(new Date(valor)).replace(',', '');

/** Lê valores como se escreve no Brasil: "1.250,50" vira 1250.5. Devolve null se não for um valor. */
export function lerValor(texto: string): number | null {
  const limpo = texto.trim().replace(/^R\$\s*/, '');
  if (!/^(\d+|\d{1,3}(\.\d{3})+)(,\d{1,2})?$/.test(limpo)) return null;
  return Number(limpo.replace(/\./g, '').replace(',', '.'));
}
