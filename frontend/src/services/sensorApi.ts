import type { ISensorUmidade, ISensorUmidadeForm } from "../interfaces/ISensorUmidade";

const API_URL =
  import.meta.env.VITE_API_URL ?? "http://localhost:8080/umi-backend/api/sensores";

async function tratarResposta<T>(resposta: Response): Promise<T> {
  if (!resposta.ok) {
    let mensagem = "Erro ao comunicar com o back-end.";

    try {
      const erro = await resposta.json();
      mensagem = erro.mensagem ?? mensagem;
    } catch {
      // Mantém mensagem padrão caso a resposta não seja JSON.
    }

    throw new Error(mensagem);
  }

  if (resposta.status === 204) {
    return undefined as T;
  }

  return resposta.json() as Promise<T>;
}

export const sensorApi = {
  async listar(): Promise<ISensorUmidade[]> {
    const resposta = await fetch(API_URL);
    return tratarResposta<ISensorUmidade[]>(resposta);
  },

  async buscarPorId(id: number): Promise<ISensorUmidade> {
    const resposta = await fetch(`${API_URL}/${id}`);
    return tratarResposta<ISensorUmidade>(resposta);
  },

  async cadastrar(sensor: ISensorUmidadeForm): Promise<ISensorUmidade> {
    const resposta = await fetch(API_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(sensor),
    });

    return tratarResposta<ISensorUmidade>(resposta);
  },

  async atualizar(id: number, sensor: ISensorUmidadeForm): Promise<ISensorUmidade> {
    const resposta = await fetch(`${API_URL}/${id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(sensor),
    });

    return tratarResposta<ISensorUmidade>(resposta);
  },

  async excluir(id: number): Promise<void> {
    const resposta = await fetch(`${API_URL}/${id}`, {
      method: "DELETE",
    });

    await tratarResposta<void>(resposta);
  },
};
