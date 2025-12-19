import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BeneficioService } from './services/beneficio.service';
import { Beneficio, TransferRequest } from './models/beneficio';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  title = 'Gerenciamento de Benefícios';
  beneficios: Beneficio[] = [];
  selectedBeneficio: Beneficio | null = null;
  showModal = false;
  showTransferModal = false;
  isEditMode = false;
  errorMessage = '';
  successMessage = '';
  
  // Formulário de benefício
  formBeneficio: Beneficio = {
    id: null,
    nome: '',
    descricao: '',
    valor: null,
    ativo: true,
    version: null
  };

  // Formulário de transferência
  transferForm = {
    fromId: null as number | null,
    toId: null as number | null,
    amount: null as number | null
  };

  constructor(private beneficioService: BeneficioService) {}

  ngOnInit() {
    this.loadBeneficios();
  }

  loadBeneficios() {
    this.beneficioService.getAll().subscribe({
      next: (data) => {
        this.beneficios = data;
      },
      error: (error) => {
        this.showError('Erro ao carregar benefícios: ' + (error.error?.message || error.message));
      }
    });
  }

  openCreateModal() {
    this.isEditMode = false;
    this.formBeneficio = {
      id: null,
      nome: '',
      descricao: '',
      valor: null,
      ativo: true,
      version: null
    };
    this.errorMessage = '';
    this.successMessage = '';
    this.showModal = true;
  }

  openEditModal(beneficio: Beneficio) {
    this.isEditMode = true;
    this.formBeneficio = { ...beneficio };
    this.errorMessage = '';
    this.successMessage = '';
    this.showModal = true;
  }

  openTransferModal() {
    this.transferForm = {
      fromId: null,
      toId: null,
      amount: null
    };
    this.errorMessage = '';
    this.successMessage = '';
    this.showTransferModal = true;
  }

  closeModal() {
    this.showModal = false;
    this.showTransferModal = false;
  }

  saveBeneficio() {
    this.errorMessage = '';
    
    if (!this.formBeneficio.nome || !this.formBeneficio.valor) {
      this.errorMessage = 'Nome e valor são obrigatórios';
      return;
    }

    if (this.isEditMode && this.formBeneficio.id) {
      this.beneficioService.update(this.formBeneficio.id, this.formBeneficio).subscribe({
        next: () => {
          this.showSuccess('Benefício atualizado com sucesso!');
          this.closeModal();
          this.loadBeneficios();
        },
        error: (error) => {
          this.errorMessage = error.error?.message || 'Erro ao atualizar benefício';
        }
      });
    } else {
      this.beneficioService.create(this.formBeneficio).subscribe({
        next: () => {
          this.showSuccess('Benefício criado com sucesso!');
          this.closeModal();
          this.loadBeneficios();
        },
        error: (error) => {
          this.errorMessage = error.error?.message || 'Erro ao criar benefício';
        }
      });
    }
  }

  deleteBeneficio(id: number) {
    if (confirm('Deseja realmente remover este benefício?')) {
      this.beneficioService.delete(id).subscribe({
        next: () => {
          this.showSuccess('Benefício removido com sucesso!');
          this.loadBeneficios();
        },
        error: (error) => {
          this.showError('Erro ao remover benefício: ' + (error.error?.message || error.message));
        }
      });
    }
  }

  executeTransfer() {
    this.errorMessage = '';
    
    if (!this.transferForm.fromId || !this.transferForm.toId || !this.transferForm.amount) {
      this.errorMessage = 'Todos os campos são obrigatórios';
      return;
    }

    if (this.transferForm.fromId === this.transferForm.toId) {
      this.errorMessage = 'Benefício de origem e destino não podem ser o mesmo';
      return;
    }

    // Criar objeto tipado corretamente para TransferRequest
    // Após validação, sabemos que os valores não são null
    const transferRequest: TransferRequest = {
      fromId: this.transferForm.fromId!,
      toId: this.transferForm.toId!,
      amount: this.transferForm.amount!
    };

    this.beneficioService.transfer(transferRequest).subscribe({
      next: () => {
        this.showSuccess('Transferência realizada com sucesso!');
        this.closeModal();
        this.loadBeneficios();
      },
      error: (error) => {
        // Tenta obter a mensagem do backend (que vem no campo 'message' do ErrorResponse)
        // O Angular HttpClient em caso de erro HTTP coloca o body da resposta em error.error
        let errorMessage = 'Erro ao realizar transferência';
        
        if (error.error) {
          // Se error.error for um objeto (JSON parseado)
          if (typeof error.error === 'object' && error.error.message) {
            errorMessage = error.error.message;
          } 
          // Se error.error for uma string (JSON não parseado)
          else if (typeof error.error === 'string') {
            try {
              const parsed = JSON.parse(error.error);
              errorMessage = parsed.message || errorMessage;
            } catch (e) {
              errorMessage = error.error;
            }
          }
        } else if (error.message) {
          errorMessage = error.message;
        }
        
        this.errorMessage = errorMessage;
        console.error('Erro na transferência:', error);
      }
    });
  }

  showError(message: string) {
    this.errorMessage = message;
    this.successMessage = '';
    setTimeout(() => this.errorMessage = '', 5000);
  }

  showSuccess(message: string) {
    this.successMessage = message;
    this.errorMessage = '';
    setTimeout(() => this.successMessage = '', 5000);
  }

  formatCurrency(value: number | null): string {
    if (value === null) return '0,00';
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(value);
  }
}

