import { createClient } from '@supabase/supabase-js';

const supabaseUrl = 'https://ivmmioqnjckhyogmgcyc.supabase.co';
const supabaseKey = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Iml2bW1pb3FuamNraHlvZ21nY3ljIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzgzNDE1NzEsImV4cCI6MjA5MzkxNzU3MX0.rjLGI0bHq6BSRmBRj-X4P8tFFhsfX-_XHWwDDsxFsD8';

export const supabase = createClient(supabaseUrl, supabaseKey);
