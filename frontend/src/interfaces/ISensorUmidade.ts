export type StatusSensor = "Normal" | "Atenção" | "Crítico";

export interface ISensorUmidade {
  id: number;
  nome: string;
  localInstalacao: string;
  umidade: number;
  status: StatusSensor;
}

export interface ISensorUmidadeForm {
  nome: string;
  localInstalacao: string;
  umidade: number;
}
