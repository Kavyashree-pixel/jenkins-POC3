import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { EmployeesComponent } from './employees.component';

@NgModule({
  declarations: [EmployeesComponent],
  imports: [CommonModule, FormsModule],   // <-- FormsModule brings ngForm/ngModel into scope
  exports: [EmployeesComponent]
})
export class ComponentsModule {}
