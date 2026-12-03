
export type NavigationGroup =
  | 'primary'
  | 'secondary'
  | 'action';

export interface NavigationItem {

  readonly id: string;

  readonly label: string;

  readonly route: string;

  readonly group: NavigationGroup;

  readonly exact: boolean;
}
