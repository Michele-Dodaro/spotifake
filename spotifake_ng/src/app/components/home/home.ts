import { Component } from '@angular/core';

@Component({
  selector: 'app-home',
  template: `
    <div class="home">
      <p>Login riuscito ✔</p>
    </div>
  `,
  styles: `
    .home {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      background: #121212;
    }
  `,
})
export class Home {}