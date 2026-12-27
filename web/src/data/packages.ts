export interface SolutionPackage {
  id: string;
  titleEn: string;
  titleHi: string;
  durationDays: number;
  durationLabelEn: string;
  durationLabelHi: string;
  priceLabel: string;
  amountInr: number;
  recommended?: boolean;
  familyOffer?: boolean;
}

export const WHATSAPP_NUMBER = '919855892912';
export const SUPPORT_EMAIL = '888healthcaresystems@gmail.com';
export const UPI_ID = '888healthcaresystems@okicici';

export const SOLUTION_PACKAGES: SolutionPackage[] = [
  {
    id: 'starter',
    titleEn: '1. Starter Pack · 2 Weeks',
    titleHi: '1. स्टार्टर पैक · 2 सप्ताह',
    durationDays: 14,
    durationLabelEn: '14 days clock',
    durationLabelHi: '14 दिनों की अवधि',
    priceLabel: '₹200',
    amountInr: 200,
    recommended: true,
  },
  {
    id: 'one_month',
    titleEn: '2. One Month Pack',
    titleHi: '2. एक माह का पैक',
    durationDays: 28,
    durationLabelEn: '28 days clock',
    durationLabelHi: '28 दिनों की अवधि',
    priceLabel: '₹400',
    amountInr: 400,
  },
  {
    id: 'three_months',
    titleEn: '3. Three Months Pack',
    titleHi: '3. तीन माह का पैक',
    durationDays: 84,
    durationLabelEn: '84 days clock (3 × 28 days)',
    durationLabelHi: '84 दिनों की अवधि (3 × 28 दिन)',
    priceLabel: '₹1,000',
    amountInr: 1000,
    familyOffer: true,
  },
  {
    id: 'six_months',
    titleEn: '4. Six Months Pack',
    titleHi: '4. छह माह का पैक',
    durationDays: 168,
    durationLabelEn: '168 days clock (6 × 28 days)',
    durationLabelHi: '168 दिनों की अवधि (6 × 28 दिन)',
    priceLabel: '₹1,800',
    amountInr: 1800,
    familyOffer: true,
  },
  {
    id: 'one_year',
    titleEn: '5. One Year Pack',
    titleHi: '5. एक वर्ष का पैक',
    durationDays: 365,
    durationLabelEn: '365 days clock (1 year)',
    durationLabelHi: '365 दिनों की अवधि (1 वर्ष)',
    priceLabel: '₹3,000',
    amountInr: 3000,
    familyOffer: true,
  },
];

export type SampleReportType = 'KUNDLI' | 'VASTU' | 'PALMISTRY' | 'NUMEROLOGY';

export function buildWhatsAppLink(text: string): string {
  return `https://wa.me/${WHATSAPP_NUMBER}?text=${encodeURIComponent(text)}`;
}
