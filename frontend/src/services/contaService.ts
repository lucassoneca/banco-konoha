import { apiRequest } from './api';
import type { Conta, Movimentacao, Operacao, TipoConta } from '../types';

const enviar = (corpo: unknown): RequestInit => ({ method: 'POST', body: JSON.stringify(corpo) });

export const listarContas = () => apiRequest<Conta[]>('/contas');
export const buscarExtrato = (id: number) => apiRequest<Movimentacao[]>(`/contas/${id}/extrato`);
export const cadastrarCliente = (nome: string, tipo: TipoConta) => apiRequest<Conta>('/clientes', enviar({ nome, tipo }));
export const abrirConta = (clienteId: number, tipo: TipoConta) => apiRequest<Conta>('/contas', enviar({ clienteId, tipo }));
export const operar = (id: number, operacao: Operacao, valor: number, destinoId?: number) =>
  apiRequest<Conta>(`/contas/${id}/${operacao}`, enviar({ valor, destinoId }));
