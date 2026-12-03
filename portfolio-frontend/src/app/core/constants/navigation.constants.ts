
import { NavigationItem } from '../models/navigation.model';

export const NAVIGATION_ITEMS: readonly NavigationItem[] = [

  {
    id: 'home',
    label: 'Home',
    route: '/',
    group: 'primary',
    exact: true
  },

  {
    id: 'about',
    label: 'About',
    route: '/about',
    group: 'primary',
    exact: true
  },

  {
    id: 'skills',
    label: 'Skills',
    route: '/skills',
    group: 'primary',
    exact: true
  },

  {
    id: 'experience',
    label: 'Experience',
    route: '/experience',
    group: 'primary',
    exact: true
  },

  {
    id: 'projects',
    label: 'Projects',
    route: '/projects',
    group: 'primary',
    exact: false
  },

  {
    id: 'education',
    label: 'Education',
    route: '/education',
    group: 'secondary',
    exact: true
  },

  {
    id: 'certifications',
    label: 'Certifications',
    route: '/certifications',
    group: 'secondary',
    exact: true
  },

  {
    id: 'achievements',
    label: 'Achievements',
    route: '/achievements',
    group: 'secondary',
    exact: true
  },

  {
    id: 'blog',
    label: 'Blog',
    route: '/blog',
    group: 'secondary',
    exact: false
  },

  {
    id: 'resume',
    label: 'Resume',
    route: '/resume',
    group: 'secondary',
    exact: true
  },

  {
    id: 'contact',
    label: 'Contact',
    route: '/contact',
    group: 'action',
    exact: true
  }

];

export const PRIMARY_NAVIGATION =
  NAVIGATION_ITEMS.filter(
    item => item.group === 'primary'
  );

export const SECONDARY_NAVIGATION =
  NAVIGATION_ITEMS.filter(
    item => item.group === 'secondary'
  );

export const ACTION_NAVIGATION =
  NAVIGATION_ITEMS.filter(
    item => item.group === 'action'
  );
