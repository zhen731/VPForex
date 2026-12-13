/**
 * Cloudflare Worker: VPForex Exchange Rate History Service
 * Performs date calculation and fetches data from Frankfurter API.
 */

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);
    const from = url.searchParams.get('from') || 'USD';
    const to = url.searchParams.get('to') || 'CNY';
    const range = url.searchParams.get('range') || '1m';

    // 1. Calculate Start Date
    const endDate = new Date();
    let startDate = new Date();

    switch (range) {
      case '1d': startDate.setDate(endDate.getDate() - 2); break; // Frankfurter sometimes needs 2 days for "last day" coverage
      case '3d': startDate.setDate(endDate.getDate() - 3); break;
      case '1w': startDate.setDate(endDate.getDate() - 7); break;
      case '3w': startDate.setDate(endDate.getDate() - 21); break;
      case '1m': startDate.setMonth(endDate.getMonth() - 1); break;
      case '1y': startDate.setFullYear(endDate.getFullYear() - 1); break;
      case 'max': startDate = new Date('1999-01-04'); break;
      default: startDate.setMonth(endDate.getMonth() - 1);
    }

    const formatDate = (date) => date.toISOString().split('T')[0];
    const startStr = formatDate(startDate);
    const endStr = formatDate(endDate);

    // 2. Fetch from Frankfurter
    // API: https://api.frankfurter.app/2020-01-01..2020-12-31?from=USD&to=GBP
    const targetUrl = `https://api.frankfurter.app/${startStr}..${endStr}?from=${from}&to=${to}`;

    try {
      const response = await fetch(targetUrl);
      if (!response.ok) throw new Error('Frankfurter API error');
      
      const data = await response.json();
      
      // 3. Transform data for Chart.js
      // data.rates is { "YYYY-MM-DD": { "CUR": value }, ... }
      const labels = Object.keys(data.rates).sort();
      const values = labels.map(date => data.rates[date][to]);

      return new Response(JSON.stringify({ labels, values, from, to }), {
        headers: {
          'Content-Type': 'application/json',
          'Access-Control-Allow-Origin': '*', // CORS for frontend
          'Cache-Control': 'public, max-age=3600' // Cache for 1 hour at edge
        }
      });
    } catch (error) {
      return new Response(JSON.stringify({ error: error.message }), {
        status: 500,
        headers: { 'Content-Type': 'application/json', 'Access-Control-Allow-Origin': '*' }
      });
    }
  }
};
