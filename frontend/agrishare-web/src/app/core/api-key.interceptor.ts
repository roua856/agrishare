import { HttpInterceptorFn } from '@angular/common/http';
import { PARTNER_API_KEY } from './config';

// Adds the partner API key to calls to the partner API only.
export const apiKeyInterceptor: HttpInterceptorFn = (req, next) => {
  if (req.url.startsWith('/partner/')) {
    return next(req.clone({ setHeaders: { 'X-API-KEY': PARTNER_API_KEY } }));
  }
  return next(req);
};