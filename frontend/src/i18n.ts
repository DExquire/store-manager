import { ref } from 'vue'

export type Locale = 'en' | 'de'

const stored = localStorage.getItem('locale') as Locale | null
export const locale = ref<Locale>(stored ?? 'en')

type Dict = Record<string, string>

const messages: Record<Locale, Dict> = {
  en: {
    'common.save': 'Save',
    'common.cancel': 'Cancel',
    'common.loading': 'Loading…',

    'header.add': '+ Add store',
    'header.logout': 'Log out',

    'nav.menu': 'Menu',
    'nav.overview': 'Overview',
    'nav.stores': 'Stores',
    'nav.reports': 'Reports',
    'nav.soon': 'soon',
    'page.title': 'Operations',
    'page.subtitle': 'Live store performance',

    'stats.total': 'Total stores',
    'stats.open': 'Open now',
    'stats.live': 'live',
    'stats.employees': 'Employees',
    'stats.revenue': 'Monthly revenue',

    'section.byCity': 'Stores by city',

    'table.store': 'Store',
    'table.city': 'City',
    'table.manager': 'Manager',
    'table.status': 'Status',
    'table.staff': 'Staff',
    'table.revenue': 'Revenue',
    'table.readOnly': 'read-only',
    'table.empty': 'No stores yet',

    'status.OPEN': 'OPEN',
    'status.CLOSED': 'CLOSED',
    'status.REMODELING': 'REMODELING',

    'actions.edit': 'Edit',
    'actions.delete': 'Delete',

    'login.subtitle': 'Sign in to continue',
    'login.username': 'Username',
    'login.password': 'Password',
    'login.signIn': 'Sign in',
    'login.signingIn': 'Signing in…',
    'login.demo': 'Demo: admin / admin123 (full access) · viewer / viewer123 (read-only)',

    'form.new': 'New store',
    'form.edit': 'Edit store',
    'form.name': 'Store name',
    'form.city': 'City',
    'form.address': 'Address',
    'form.manager': 'Manager',
    'form.status': 'Status',
    'form.employees': 'Employees',
    'form.revenue': 'Monthly revenue (€)'
  },
  de: {
    'common.save': 'Speichern',
    'common.cancel': 'Abbrechen',
    'common.loading': 'Lädt…',

    'header.add': '+ Filiale hinzufügen',
    'header.logout': 'Abmelden',

    'nav.menu': 'Menü',
    'nav.overview': 'Übersicht',
    'nav.stores': 'Filialen',
    'nav.reports': 'Berichte',
    'nav.soon': 'bald',
    'page.title': 'Betrieb',
    'page.subtitle': 'Live-Filialleistung',

    'stats.total': 'Filialen gesamt',
    'stats.open': 'Jetzt geöffnet',
    'stats.live': 'live',
    'stats.employees': 'Mitarbeiter',
    'stats.revenue': 'Monatsumsatz',

    'section.byCity': 'Filialen nach Stadt',

    'table.store': 'Filiale',
    'table.city': 'Stadt',
    'table.manager': 'Leitung',
    'table.status': 'Status',
    'table.staff': 'Personal',
    'table.revenue': 'Umsatz',
    'table.readOnly': 'nur Lesen',
    'table.empty': 'Noch keine Filialen',

    'status.OPEN': 'GEÖFFNET',
    'status.CLOSED': 'GESCHLOSSEN',
    'status.REMODELING': 'UMBAU',

    'actions.edit': 'Bearbeiten',
    'actions.delete': 'Löschen',

    'login.subtitle': 'Zum Fortfahren anmelden',
    'login.username': 'Benutzername',
    'login.password': 'Passwort',
    'login.signIn': 'Anmelden',
    'login.signingIn': 'Anmeldung…',
    'login.demo': 'Demo: admin / admin123 (Vollzugriff) · viewer / viewer123 (nur Lesen)',

    'form.new': 'Neue Filiale',
    'form.edit': 'Filiale bearbeiten',
    'form.name': 'Filialname',
    'form.city': 'Stadt',
    'form.address': 'Adresse',
    'form.manager': 'Leitung',
    'form.status': 'Status',
    'form.employees': 'Mitarbeiter',
    'form.revenue': 'Monatsumsatz (€)'
  }
}

export function setLocale(l: Locale) {
  locale.value = l
  localStorage.setItem('locale', l)
}

// Reading locale.value here makes any template calling t() reactive to language changes.
export function t(key: string): string {
  return messages[locale.value][key] ?? messages.en[key] ?? key
}

export function useI18n() {
  return { t, locale, setLocale }
}
