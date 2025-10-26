import { Injectable } from '@angular/core';

@Injectable()
export class ApprovalModule {
  import() {
    return import(
      /* webpackIgnore: true */ 'http://localhost:8080/approval.js'
    );
  }
}
