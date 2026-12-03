
import type {
  PortfolioProfile,
  SocialLink
} from '../models/portfolio.model';


// ==========================================
// 1. Portfolio Profile
// ==========================================

export const PORTFOLIO_PROFILE: PortfolioProfile = {

  fullName: 'Souvik Dutta',

  initials: 'SD',

  professionalTitle: 'Java Full Stack Developer',

  description:
    'Building scalable, secure and modern enterprise applications.',

  location: 'Kolkata, West Bengal, India',

  email: 'souvikdutta384@gmail.com',

  githubUrl: 'https://github.com/souvik199813',

  linkedinUrl: null,

  resumeUrl: null

};


// ==========================================
// 2. Social Media Links
// ==========================================

export const SOCIAL_LINKS: readonly SocialLink[] = [

  {
    id: 'github',

    label: 'GitHub',

    url: PORTFOLIO_PROFILE.githubUrl,

    external: true
  },

  {
    id: 'email',

    label: 'Email',

    url: `mailto:${PORTFOLIO_PROFILE.email}`,

    external: false
  }

];


// ==========================================
// 3. Portfolio Technology Stack
// ==========================================

export const PORTFOLIO_TECH_STACK: readonly string[] = [

  'Java 17',

  'Spring Boot',

  'Angular',

  'PostgreSQL',

  'Redis',

  'Docker'

];
