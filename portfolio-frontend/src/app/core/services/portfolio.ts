
import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';

import {
  PORTFOLIO_PROFILE,
  SOCIAL_LINKS,
  PORTFOLIO_TECH_STACK
} from '../constants/portfolio.constants';

import type {
  PortfolioProfile,
  SocialLink
} from '../models/portfolio.model';

@Injectable({
  providedIn: 'root'
})
export class PortfolioService {

  // Get portfolio profile information
  getProfile(): Observable<PortfolioProfile> {
    return of(PORTFOLIO_PROFILE);
  }

  // Get social media links
  getSocialLinks(): Observable<readonly SocialLink[]> {
    return of(SOCIAL_LINKS);
  }

  // Get portfolio technology stack
  getTechnologyStack(): Observable<readonly string[]> {
    return of(PORTFOLIO_TECH_STACK);
  }

}
