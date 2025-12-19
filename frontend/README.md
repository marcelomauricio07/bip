# Frontend Angular - BIP Teste Integrado

## 📋 Descrição

Frontend Angular para gerenciamento de benefícios, desenvolvido como parte do teste integrado fullstack.

## 🚀 Como Executar

### Pré-requisitos

- Node.js 18+ e npm
- Angular CLI: `npm install -g @angular/cli`

### Instalação

```bash
# Instalar dependências
npm install

# Executar em modo desenvolvimento
ng serve
```

A aplicação estará disponível em: `http://localhost:4200`

### Build para Produção

```bash
ng build
```

## 📁 Estrutura

```
src/
├── app/
│   ├── app.component.ts/html/css  # Componente principal
│   ├── models/
│   │   └── beneficio.ts           # Interfaces TypeScript
│   └── services/
│       └── beneficio.service.ts   # Serviço HTTP
├── index.html
├── main.ts                        # Bootstrap da aplicação
└── styles.css                     # Estilos globais
```

## 🎨 Funcionalidades

- ✅ Listagem de benefícios
- ✅ Criação de novos benefícios
- ✅ Edição de benefícios existentes
- ✅ Remoção de benefícios (soft delete)
- ✅ Transferência de valores entre benefícios
- ✅ Validações de formulário
- ✅ Tratamento de erros
- ✅ Interface responsiva e moderna

## 🔌 Integração com Backend

O frontend consome a API REST do backend em `http://localhost:8080/api/v1/beneficios`.

Certifique-se de que o backend está rodando antes de iniciar o frontend.
