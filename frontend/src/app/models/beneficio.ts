export interface Beneficio {
  id: number | null;
  nome: string;
  descricao?: string;
  valor: number | null;
  ativo: boolean;
  version: number | null;
}

export interface TransferRequest {
  fromId: number;
  toId: number;
  amount: number;
}

