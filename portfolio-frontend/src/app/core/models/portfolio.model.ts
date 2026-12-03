
export interface PortfolioProfile {

  readonly fullName: string;

  readonly initials: string;

  readonly professionalTitle: string;

  readonly description: string;

  readonly location: string;

  readonly email: string;

  readonly githubUrl: string;

  readonly linkedinUrl: string | null;

  readonly resumeUrl: string | null;

}

export interface SocialLink {

  readonly id: string;

  readonly label: string;

  readonly url: string;

  readonly external: boolean;

}
