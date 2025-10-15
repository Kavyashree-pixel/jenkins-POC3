import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { RouterModule } from '@angular/router';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule } from '@angular/forms';


// If these are NOT standalone, keep them in declarations.
// If any of them are standalone, move them to `imports` instead.
import { LoginComponent } from './components/login.component';
import { ForgotPasswordComponent } from './components/forgot-password.component';
import { EmployeesComponent } from './components/employees.component';
import { DepartmentsComponent } from './components/departments.component';

import { routes } from './app.routes';
import { AuthInterceptor } from './auth.interceptor';
import { AppComponent } from './components/app.component';

@NgModule({
  // ⬇️ Do NOT declare standalone components here
  declarations: [
    // Remove AppComponent from here since it's standalone
    LoginComponent,
    ForgotPasswordComponent,
    EmployeesComponent,
    DepartmentsComponent
  ],
  imports: [
    BrowserModule,
    HttpClientModule,
    FormsModule,                 // enables ngForm/ngModel
    RouterModule.forRoot(routes),
    AppComponent                 // ⬅️ IMPORT the standalone AppComponent
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]      // you can still bootstrap a standalone component here
})
export class AppModule {}




