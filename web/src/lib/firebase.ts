import { initializeApp, type FirebaseApp } from 'firebase/app';
import {
  getAuth,
  GoogleAuthProvider,
  signInWithPopup,
  signInWithRedirect,
  signOut,
  onAuthStateChanged,
  type User,
} from 'firebase/auth';
import {
  getFirestore,
  collection,
  addDoc,
  onSnapshot,
  query,
  where,
  orderBy,
  serverTimestamp,
  type Firestore,
} from 'firebase/firestore';

const apiKey = import.meta.env.VITE_FIREBASE_API_KEY || '';
const appId = import.meta.env.VITE_FIREBASE_WEB_APP_ID || '';
const projectId = import.meta.env.VITE_FIREBASE_PROJECT_ID || 'gen-lang-client-0521164729';
const authDomain = import.meta.env.VITE_FIREBASE_AUTH_DOMAIN || `${projectId}.firebaseapp.com`;
const storageBucket = import.meta.env.VITE_FIREBASE_STORAGE_BUCKET || `${projectId}.firebasestorage.app`;
const messagingSenderId = import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID || '982144797901';
const databaseId =
  import.meta.env.VITE_FIRESTORE_DATABASE_ID ||
  'ai-studio-android-astrolab-189eb28e-e53b-44e3-944c-aa475e27279f';

export const isFirebaseConfigured = Boolean(apiKey && appId);

let app: FirebaseApp | null = null;
let db: Firestore | null = null;

if (isFirebaseConfigured) {
  app = initializeApp({
    apiKey,
    authDomain,
    projectId,
    storageBucket,
    messagingSenderId,
    appId,
  });
  db = getFirestore(app, databaseId);
}

export const auth = app ? getAuth(app) : null;
export const firestore = db;

export async function signInWithGoogleSmart(): Promise<void> {
  if (!auth) throw new Error('Firebase Web credentials not configured yet.');
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: 'select_account' });
  const isStandaloneIos =
    window.matchMedia('(display-mode: standalone)').matches &&
    /iPad|iPhone|iPod/.test(navigator.userAgent);
  if (isStandaloneIos) {
    await signInWithRedirect(auth, provider);
    return;
  }
  try {
    await signInWithPopup(auth, provider);
  } catch {
    await signInWithRedirect(auth, provider);
  }
}

export async function logoutUser(): Promise<void> {
  if (auth) await signOut(auth);
}

export function subscribeAuth(cb: (user: User | null) => void): () => void {
  if (!auth) {
    cb(null);
    return () => {};
  }
  return onAuthStateChanged(auth, cb);
}

export interface SharedChartRecord {
  id: string;
  userId: string;
  ownerEmail: string;
  ownerName: string;
  localChartId: number;
  name: string;
  year: number;
  month: number;
  day: number;
  hour: number;
  minute: number;
  utcOffsetMinutes: number;
  latitude: number;
  longitude: number;
  locationName: string;
  notes: string;
  seenByParent: boolean;
}

export interface MasterPackageRecord {
  id: string;
  personName: string;
  packageTitle: string;
  priceLabel: string;
  durationDays: number;
  paymentConfirmed: boolean;
  confirmed: boolean;
  confirmedAtMillis: number;
  registeredAtMillis: number;
}

export async function saveSharedChart(
  user: User,
  input: Omit<SharedChartRecord, 'id' | 'userId' | 'ownerEmail' | 'ownerName' | 'seenByParent'>
): Promise<void> {
  if (!firestore) throw new Error('Cloud sync is not configured.');
  await addDoc(collection(firestore, 'shared_charts'), {
    userId: user.uid,
    ownerEmail: user.email || '',
    ownerName: user.displayName || 'Astrolabe User',
    ...input,
    seenByParent: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export function subscribeUserCharts(
  userId: string,
  cb: (charts: SharedChartRecord[]) => void,
  onError?: (err: string) => void
): () => void {
  if (!firestore) {
    cb([]);
    return () => {};
  }
  const q = query(
    collection(firestore, 'shared_charts'),
    where('userId', '==', userId),
    orderBy('updatedAt', 'desc')
  );
  return onSnapshot(
    q,
    (snap) => {
      cb(snap.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<SharedChartRecord, 'id'>) })));
    },
    (err) => onError?.(err.message)
  );
}

export function subscribeUserPackages(
  userId: string,
  cb: (rows: MasterPackageRecord[]) => void,
  onError?: (err: string) => void
): () => void {
  if (!firestore) {
    cb([]);
    return () => {};
  }
  const q = query(collection(firestore, 'master_db'), where('userId', '==', userId));
  return onSnapshot(
    q,
    (snap) => {
      cb(snap.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<MasterPackageRecord, 'id'>) })));
    },
    (err) => onError?.(err.message)
  );
}
